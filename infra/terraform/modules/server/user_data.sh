#!/bin/bash
set -eux

retry() {
  for _ in 1 2 3 4 5; do
    "$@" && return 0
    sleep 10
  done
  return 1
}

dd if=/dev/zero of=/swapfile bs=1M count=2048
chmod 600 /swapfile
mkswap /swapfile
swapon /swapfile
echo '/swapfile none swap sw 0 0' >> /etc/fstab

echo 'vm.swappiness=10' > /etc/sysctl.d/99-swap.conf
sysctl -p /etc/sysctl.d/99-swap.conf

retry dnf install -y docker amazon-cloudwatch-agent
systemctl enable --now docker
usermod -aG docker ec2-user

COMPOSE_DIR=/usr/local/lib/docker/cli-plugins
mkdir -p "$COMPOSE_DIR"
retry curl -fsSL -o "$COMPOSE_DIR/docker-compose" \
  https://github.com/docker/compose/releases/download/v5.8.1/docker-compose-linux-aarch64

echo "e169103deb35aa6633a78eca0a2a0658275d573dd689a33c839c71badfa00cce  $COMPOSE_DIR/docker-compose" | sha256sum -c
chmod +x "$COMPOSE_DIR/docker-compose"

mkdir -p /opt/geulk
chown ec2-user:ec2-user /opt/geulk
