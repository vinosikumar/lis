package com.example.demo.controller;

import com.example.demo.service.RecordGroupService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/recordgroup")
//@RequiredArgsConstructor
public class RecordGroupController {

    private final RecordGroupService redisService;

    public RecordGroupController(RecordGroupService redisService) {
        this.redisService = redisService;
    }

    /**
     * Create a new record group with an empty list.
     */
    @PostMapping("/create")
    public ResponseEntity<?> createRecordGroup(@RequestParam String groupName, @RequestParam String functionName, @RequestParam String userId, @RequestParam String currentDate) {
        if (redisService.groupExists(groupName, functionName, userId, currentDate)) {
            return ResponseEntity.badRequest().body("Group with name '" + groupName + "' already exists");
        }
        redisService.createRecordGroup(groupName, functionName, userId, currentDate);
        return ResponseEntity.ok("Group created with empty list");
    }

    /**
     * Add a new data entry to the specified group.
     */
    @PostMapping("/addData")
    public ResponseEntity<?> addRowToRecordGroup(@RequestParam String groupName, @RequestParam String functionName, @RequestParam String userId, @RequestParam String currentDate, @RequestBody Map<String, Object> data) {
        if (!redisService.groupExists(groupName, functionName, userId, currentDate)) {
            return ResponseEntity.badRequest().body("Group with name '" + groupName + "' does not exist");
        }
        redisService.addRowToRecordGroup(groupName, functionName, userId, currentDate, data);
        return ResponseEntity.ok("Data added to group");
    }

    /**
     * Update data by index in the specified group.
     */
    @PutMapping("/updateByIndex")
    public ResponseEntity<?> updateRowByIndex(
        @RequestParam String groupName,
        @RequestParam String functionName,
        @RequestParam String userId,
        @RequestParam String currentDate,
        @RequestParam int index,
        @RequestBody Map<String, Object> newData) {

        if (!redisService.groupExists(groupName, functionName, userId, currentDate)) {
            return ResponseEntity.badRequest().body("Group with name '" + groupName + "' does not exist");
        }

        try {
            redisService.updateRowByIndex(groupName, functionName, userId, currentDate, index, newData);
            return ResponseEntity.ok("Data at index " + index + " updated.");
        } catch (IndexOutOfBoundsException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Get the full data list for a given Redis key (group).
     */
    @GetMapping("/getByRedisKey")
    public ResponseEntity<?> fetchAllRecordRow(@RequestParam String groupName, @RequestParam String functionName, @RequestParam String userId, @RequestParam String currentDate) {
        if (!redisService.groupExists(groupName, functionName, userId, currentDate)) {
            return ResponseEntity.badRequest().body("Group with name '" + groupName + "' does not exist");
        }
        List<Map<String, Object>> data = redisService.fetchAllRecordRow(groupName, functionName, userId, currentDate);
        return ResponseEntity.ok(Collections.singletonMap(groupName, data));
    }

    /**
     * Delete a group from Redis.
     */
    @DeleteMapping("/deleteByRedisKey")
    public ResponseEntity<?> deleteAllRecordRow(@RequestParam String groupName, @RequestParam String functionName, @RequestParam String userId, @RequestParam String currentDate) {
        if (!redisService.groupExists(groupName, functionName, userId, currentDate)) {
            return ResponseEntity.badRequest().body("Group with name '" + groupName + "' does not exist");
        }
        redisService.deleteAllRecordRow(groupName, functionName, userId, currentDate);
        return ResponseEntity.ok("Group deleted");
    }

    /**
     * Get a specific data entry by index from a given group.
     */
    @GetMapping("/getByIndex")
    public ResponseEntity<?> fetchRecordRow(@RequestParam String groupName, @RequestParam String functionName, @RequestParam String userId, @RequestParam String currentDate, @RequestParam int index) {
        if (!redisService.groupExists(groupName, functionName, userId, currentDate)) {
            return ResponseEntity.badRequest().body("Group with name '" + groupName + "' does not exist");
        }
        try {
            Map<String, Object> data = redisService.fetchRecordRow(groupName, functionName, userId, currentDate, index);
            return ResponseEntity.ok(data);
        } catch (IndexOutOfBoundsException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
