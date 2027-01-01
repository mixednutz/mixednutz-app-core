package net.mixednutz.app.server.entity.post;

import java.time.ZonedDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.TableGenerator;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeInfo.As;

@Entity
@Table(name="notification")
@Inheritance(strategy=InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(
    name="type",
    discriminatorType=DiscriminatorType.STRING
)
@JsonTypeInfo(property = "type", 
	use = com.fasterxml.jackson.annotation.JsonTypeInfo.Id.NAME, 
	include = As.PROPERTY, visible=true) 
public class AbstractNotification implements PostNotification {
	
	private Long id;
	private String type;
	private ZonedDateTime dateCreated;
	private Long userId;
	
	public AbstractNotification(String type) {
		this(type, null);
	}
	public AbstractNotification(String type, Long userId) {
		super();
		this.type = type;
		this.userId = userId;
	}
	
	@PrePersist
	public void onPersist() {
		this.setDateCreated(ZonedDateTime.now());
	}
	
	@Id
	@Column(name="notification_id")
	@GeneratedValue(strategy = GenerationType.TABLE, generator = "hibernate_sequences")
	@TableGenerator(name = "hibernate_sequences", table = "hibernate_sequences",
		pkColumnName = "sequence_name", valueColumnName = "next_val",
		pkColumnValue = "default", allocationSize = 1)
	public Long getId(){
		return id;
	}
	
	public void setId(Long id) {
		this.id = id;
	}

	@Column(name="type",insertable=false, updatable=false)
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public ZonedDateTime getDateCreated() {
		return dateCreated;
	}
	public void setDateCreated(ZonedDateTime dateCreated) {
		this.dateCreated = dateCreated;
	}
	public Long getUserId() {
		return userId;
	}
	public void setUserId(Long userId) {
		this.userId = userId;
	}


}
