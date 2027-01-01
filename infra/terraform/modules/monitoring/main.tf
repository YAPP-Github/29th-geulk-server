resource "aws_cloudwatch_log_group" "app" {
  name = "/${var.name_prefix}/server"

  retention_in_days = 14
}

resource "aws_sns_topic" "alerts" {
  name = "${var.name_prefix}-alerts"
}

resource "aws_sns_topic_subscription" "email" {
  topic_arn = aws_sns_topic.alerts.arn
  protocol  = "email"
  endpoint  = var.alert_email
}

locals {
  alarms = {
    server-down = {
      description = "서버 상태 검사 실패. 콘솔에서 EC2 상태를 확인한다"
      namespace   = "AWS/EC2"
      metric      = "StatusCheckFailed"
      statistic   = "Maximum"
      comparison  = "GreaterThanOrEqualToThreshold"
      threshold   = 1
      period      = 60
      evaluations = 3
      missing     = "notBreaching"
      dimensions  = { InstanceId = var.instance_id }
    }

    app-down = {
      description = "java 프로세스가 없다. 서버에서 docker compose ps와 logs app을 확인한다"
      namespace   = "CWAgent"
      metric      = "procstat_lookup_pid_count"
      statistic   = "Maximum"
      comparison  = "LessThanThreshold"
      threshold   = 1
      period      = 60
      evaluations = 5 # 배포할 때 잠깐 꺼지는 것은 무시한다
      missing     = "breaching"
      dimensions  = { InstanceId = var.instance_id }
    }

    swap-high = {
      description = "스왑을 30분 넘게 절반 이상 쓰고 있다. 서버를 t4g.small로 키울 때다"
      namespace   = "CWAgent"
      metric      = "swap_used_percent"
      statistic   = "Average"
      comparison  = "GreaterThanThreshold"
      threshold   = 50
      period      = 300
      evaluations = 6
      missing     = "notBreaching"
      dimensions  = { InstanceId = var.instance_id }
    }

    disk-high = {
      description = "서버 디스크를 80% 넘게 썼다. docker image prune으로 옛 이미지를 정리한다"
      namespace   = "CWAgent"
      metric      = "disk_used_percent"
      statistic   = "Maximum"
      comparison  = "GreaterThanThreshold"
      threshold   = 80
      period      = 300
      evaluations = 3
      missing     = "notBreaching"
      dimensions  = { InstanceId = var.instance_id }
    }

    db-storage-low = {
      description = "DB 디스크가 4GB도 안 남았다. 가득 차면 DB가 멈춘다"
      namespace   = "AWS/RDS"
      metric      = "FreeStorageSpace"
      statistic   = "Minimum"
      comparison  = "LessThanThreshold"
      threshold   = 4 * 1024 * 1024 * 1024
      period      = 300
      evaluations = 3
      missing     = "notBreaching"
      dimensions  = { DBInstanceIdentifier = var.database_id }
    }

    db-cpu-high = {
      description = "DB CPU가 15분 넘게 80%를 넘었다. 느린 쿼리를 확인한다"
      namespace   = "AWS/RDS"
      metric      = "CPUUtilization"
      statistic   = "Average"
      comparison  = "GreaterThanThreshold"
      threshold   = 80
      period      = 300
      evaluations = 3
      missing     = "notBreaching"
      dimensions  = { DBInstanceIdentifier = var.database_id }
    }
  }
}

resource "aws_cloudwatch_metric_alarm" "main" {
  for_each = local.alarms

  alarm_name          = "${var.name_prefix}-${each.key}"
  alarm_description   = each.value.description
  namespace           = each.value.namespace
  metric_name         = each.value.metric
  statistic           = each.value.statistic
  comparison_operator = each.value.comparison
  threshold           = each.value.threshold
  period              = each.value.period
  evaluation_periods  = each.value.evaluations
  treat_missing_data  = each.value.missing
  dimensions          = each.value.dimensions

  alarm_actions = [aws_sns_topic.alerts.arn]
  ok_actions    = [aws_sns_topic.alerts.arn]
}

resource "aws_budgets_budget" "monthly" {
  name         = "${var.name_prefix}-monthly"
  budget_type  = "COST"
  time_unit    = "MONTHLY"
  limit_amount = var.monthly_budget_usd
  limit_unit   = "USD"

  notification {
    notification_type          = "ACTUAL"
    comparison_operator        = "GREATER_THAN"
    threshold                  = 80
    threshold_type             = "PERCENTAGE"
    subscriber_email_addresses = [var.alert_email]
  }

  notification {
    notification_type          = "FORECASTED"
    comparison_operator        = "GREATER_THAN"
    threshold                  = 100
    threshold_type             = "PERCENTAGE"
    subscriber_email_addresses = [var.alert_email]
  }
}
