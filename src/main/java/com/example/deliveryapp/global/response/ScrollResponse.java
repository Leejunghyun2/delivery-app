package com.example.deliveryapp.global.response;

import java.util.List;

public record ScrollResponse<T>(
		List<T> content,
		boolean hasNext,
		Long nextCursor
) {

}
