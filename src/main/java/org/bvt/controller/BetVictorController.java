package org.bvt.controller;


import org.bvt.dto.ResultDto;
import org.bvt.service.BetVictorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/betvictor")
public class BetVictorController {

    private final BetVictorService bvtService;

    @Autowired
    public BetVictorController(BetVictorService bvtService){
        this.bvtService = bvtService;
    }

    @RequestMapping(value = "/text", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ResultDto> text(@RequestParam("p") int p) {
        if (p <= 0)
            return ResponseEntity.badRequest().build();

        return ResponseEntity.ok(bvtService.processText(p));
    }
}
