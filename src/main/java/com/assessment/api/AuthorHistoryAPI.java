package com.assessment.api;

import com.assessment.response.AuthorHistoryResponse;
import com.assessment.exception.*;
import com.assessment.service.AuthorHistoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("api/authors")
public class AuthorHistoryAPI {

    private AuthorHistoryService authorHistoryService;

    public AuthorHistoryAPI(AuthorHistoryService authorHistoryService) {
        this.authorHistoryService = authorHistoryService;
    }

    @GetMapping("{author}/history")
    public AuthorHistoryResponse getAuthorHistory(@PathVariable String author) throws IOException, InterruptedException {
        List<String> history = authorHistoryService.getAuthorHistory(author);
        return AuthorHistoryResponse.of(author, history);
    }

    @ExceptionHandler(ApiTimeOutException.class)
    public ProblemDetail handleApiTimeOutException(Exception e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.GATEWAY_TIMEOUT, "The UpStream API taken too long time");
    }

    @ExceptionHandler(ApiConnectionException.class)
    public ProblemDetail handleApiConnectionException(Exception e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, "The UpStream can't be reached");
    }


    @ExceptionHandler({ApiResponseException.class, ApiParseException.class, ApiValidationException.class})
    public ProblemDetail handleBadUpstreamException(Exception e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, "The UpStream API return bad response");
    }

}
