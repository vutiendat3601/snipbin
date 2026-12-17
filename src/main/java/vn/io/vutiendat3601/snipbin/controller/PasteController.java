package vn.io.vutiendat3601.snipbin.controller;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.io.vutiendat3601.snipbin.model.request.CreatePasteRequest;
import vn.io.vutiendat3601.snipbin.model.response.CreatePasteResponse;
import vn.io.vutiendat3601.snipbin.model.response.PasteResponse;
import vn.io.vutiendat3601.snipbin.paste.PasteService;

@RequiredArgsConstructor
@RequestMapping("v1/pastes")
@RestController
public class PasteController {
  private final PasteService pasteService;

  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Get Paste successfully."),
    @ApiResponse(responseCode = "404", description = "Paste is not found.")
  })
  @GetMapping("{key}")
  public ResponseEntity<PasteResponse> getPaste(@PathVariable("key") String key) {
    var pasteResponse = pasteService.getPaste(key);
    return ResponseEntity.ok(pasteResponse);
  }

  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Get Paste successfully."),
    @ApiResponse(responseCode = "404", description = "Paste is not found.")
  })
  @GetMapping(path = "raw/{key}", produces = MediaType.TEXT_PLAIN_VALUE)
  public ResponseEntity<String> getRawPaste(@PathVariable("key") String key) {
    var rawPaste = pasteService.getRawPaste(key);
    var responseHeaders = new HttpHeaders();
    responseHeaders.add(HttpHeaders.CACHE_CONTROL, "public, max-age=" + rawPaste.ttlSeconds());
    return ResponseEntity.ok().headers(responseHeaders).body(rawPaste.body());
  }

  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Paste was created successfully."),
    @ApiResponse(responseCode = "409", description = "Alias was already taken.")
  })
  @PostMapping
  public ResponseEntity<CreatePasteResponse> createPaste(
      @Valid @RequestBody CreatePasteRequest createPasteRequest) {
    var createPasteReponse = pasteService.createPaste(createPasteRequest);
    return ResponseEntity.created(URI.create("/v1/pastes/" + createPasteReponse.key()))
        .body(createPasteReponse);
  }

  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "Deleted Paste successfully."),
    @ApiResponse(responseCode = "404", description = "Paste is not found.")
  })
  @DeleteMapping(path = "{key}")
  public ResponseEntity<?> deletePaste(@PathVariable("key") String key) {
    pasteService.deletePaste(key);
    return ResponseEntity.noContent().build();
  }
}
