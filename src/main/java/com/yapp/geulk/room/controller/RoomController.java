package com.yapp.geulk.room.controller;

import com.yapp.geulk.global.auth.LoginMember;
import com.yapp.geulk.room.dto.request.CreateRoomRequest;
import com.yapp.geulk.room.dto.response.RoomResponse;
import com.yapp.geulk.room.service.RoomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.HttpStatus.CREATED;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/rooms")
public class RoomController {

    private final RoomService roomService;

    @PostMapping
    public ResponseEntity<RoomResponse> createRoom(
            @LoginMember Long memberId,
            @Valid @RequestBody CreateRoomRequest request
    ) {
        return ResponseEntity.status(CREATED).body(roomService.createRoom(memberId, request));
    }
}
