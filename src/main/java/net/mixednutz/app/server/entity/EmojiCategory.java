package net.mixednutz.app.server.entity;

import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name="Emoji_Category")
public class EmojiCategory {

	private Integer id;
	private String name;
	private List<EmojiSubCategory> subCategories;
	
	@Id
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	@JsonIgnore
	@OneToMany(mappedBy="parentCategory", cascade=CascadeType.ALL, orphanRemoval=true)
	public List<EmojiSubCategory> getSubCategories() {
		return subCategories;
	}
	public void setSubCategories(List<EmojiSubCategory> subCategories) {
		this.subCategories = subCategories;
	}
		
}
