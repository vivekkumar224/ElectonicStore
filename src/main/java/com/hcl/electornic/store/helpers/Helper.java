package com.hcl.electornic.store.helpers;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;

import com.hcl.electornic.store.dtos.PageableResponse;


public class Helper {
	
	public static <U,V> PageableResponse<V> getPageableResponse(Page<U> page,Class<V> type)
	{
		List<U> users = page.getContent();
		List<V> userDtos = users.stream().map(object -> new ModelMapper().map(object, type)).collect(Collectors.toList());
		PageableResponse<V> pageableResponse=new PageableResponse<V>();
		pageableResponse.setContent(userDtos);
		pageableResponse.setPageNumber(page.getNumber());
		pageableResponse.setPageSize(page.getSize());
		pageableResponse.setTotalElements(page.getTotalElements());
		pageableResponse.setTotalpages(page.getTotalPages());
		pageableResponse.setLastpage(page.isLast());
		return pageableResponse;
	}

}
