package com.hcl.electornic.store.entities;

import java.util.Date;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.annotations.ManyToAny;

import lombok.Data;
@Data
@Entity
@Table(name="products")
public class Product {
	@Id
	private String productId;
	private String productTitle;
	private String description;
	private Integer price;
	private Integer discountedPrice;
	private Integer quantity;
	private Date addedDat;
	private boolean live;
	private boolean stock;
	private String productImage;
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="category")
	private Category category;

}
