package com.assessment.response;

import java.util.List;

public record AuthorHistoryResponse (String author, int totalRecords,
                                     List<String> history){

    public static AuthorHistoryResponse of(String author,List<String> history){
         return new AuthorHistoryResponse(author,history.size(),history);
    }

}
