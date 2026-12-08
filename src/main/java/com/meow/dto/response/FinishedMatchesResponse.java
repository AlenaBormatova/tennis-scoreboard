package com.meow.dto.response;

import java.util.List;

public record FinishedMatchesResponse(List<FinishedMatchResponse> matches, int currentPage, int totalPages) {
}