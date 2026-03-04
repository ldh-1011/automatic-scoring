package udpm.hn.server.core.admin.block.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.core.admin.block.model.request.CreateUpdateBlockRequest;
import udpm.hn.server.core.admin.block.service.BlockService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_BLOCK)
public class BlockRestController {

    private final BlockService blockService;

    @GetMapping("/{semesterId}")
    public ResponseEntity<?> getAllBlockBySemesterId(@PathVariable String semesterId) {
        return Helper.createResponseEntity(blockService.getAllBlockBySemesterId(semesterId));
    }

    @PostMapping
    public ResponseEntity<?> createBlock(@RequestBody CreateUpdateBlockRequest createUpdateBlockRequest) {
        return Helper.createResponseEntity(blockService.createBlock(createUpdateBlockRequest));
    }

    @GetMapping("/get/{blockId}")
    public ResponseEntity<?> getDetailBlock(@PathVariable String blockId) {
        return Helper.createResponseEntity(blockService.getDetailBlock(blockId));
    }

    @PutMapping("/{blockId}")
    public ResponseEntity<?> updateBlock(@PathVariable String blockId, @RequestBody CreateUpdateBlockRequest createUpdateBlockRequest) {
        return Helper.createResponseEntity(blockService.updateBlock(blockId, createUpdateBlockRequest));
    }

    @PutMapping("/status/{blockId}")
    public ResponseEntity<?> changeStatusBlock(@PathVariable String blockId) {
        return Helper.createResponseEntity(blockService.changeStatusBlock(blockId));
    }

}
