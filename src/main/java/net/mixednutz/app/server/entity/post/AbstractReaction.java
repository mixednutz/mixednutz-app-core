package net.mixednutz.app.server.entity.post;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.ConstraintMode;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.NotFound;
import org.hibernate.annotations.NotFoundAction;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeInfo.As;

import net.mixednutz.app.server.entity.Emoji;
import net.mixednutz.app.server.entity.User;

@Entity
@Table(name="reaction")
@Inheritance(strategy=InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(
    name="type",
    discriminatorType=DiscriminatorType.STRING
)
@JsonTypeInfo(property = "type", 
	use = com.fasterxml.jackson.annotation.JsonTypeInfo.Id.NAME, 
	include = As.PROPERTY, visible=true) 
public abstract class AbstractReaction implements PostReaction {

	private Long id;
	private Instant dateCreated;
	private Long userIdCreated;
	private String type;
	private Emoji emoji;
	private String emojiId;
	private Long reactorId;
	private User reactor;
	
	public AbstractReaction(String type) {
		this(type, null, null);
	}

	public AbstractReaction(String type, String emojiId) {
		this(type, emojiId, null);
	}
	
	public AbstractReaction(String type, String emojiId, Long reactorId) {
		super();
		this.type = type;
		this.emojiId = emojiId;
		this.reactorId = reactorId;
	}
	
	@PrePersist
	public void onPersist() {
		dateCreated = Instant.now();
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth.isAuthenticated()) {
			User user = (User) auth.getPrincipal();
			this.userIdCreated = user.getUserId();
		}
	}
	
	@Id
	@Column(name="reaction_id")
	@GeneratedValue(generator="system-native")
	@GenericGenerator(name="system-native", strategy = "native")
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

	@ManyToOne
	@JoinColumn(name="emoji_code",insertable=false, updatable=false, 
		foreignKey=@ForeignKey(ConstraintMode.NO_CONSTRAINT))
	public Emoji getEmoji() {
		return emoji;
	}

	public void setEmoji(Emoji emoji) {
		this.emoji = emoji;
	}

	@Column(name="reactor_id", insertable=true, updatable=false)
	public Long getReactorId() {
		return reactorId;
	}

	public void setReactorId(Long reactorId) {
		this.reactorId = reactorId;
	}
	
	@ManyToOne
	@JoinColumn(name="reactor_id", insertable=false, updatable=false,
		foreignKey=@ForeignKey(ConstraintMode.NO_CONSTRAINT))
	@NotFound(action=NotFoundAction.IGNORE)
	@JsonIgnore
	public User getReactor() {
		return reactor;
	}

	public void setReactor(User reactor) {
		this.reactor = reactor;
	}
	
	@Transient
	public String getReactorUsername() {
		return reactor!=null?reactor.getUsername():null;
	}

	@Column(name="emoji_code", insertable=true, updatable=false)
	public String getEmojiId() {
		return emojiId;
	}

	public void setEmojiId(String emojiId) {
		this.emojiId = emojiId;
	}

	@Column(name="date_created", insertable=true, updatable=false)
	public Instant getDateCreated() {
		return dateCreated;
	}

	public void setDateCreated(Instant dateCreated) {
		this.dateCreated = dateCreated;
	}

	@Column(name="user_created", insertable=true, updatable=false)
	public Long getUserIdCreated() {
		return userIdCreated;
	}
	
	public void setUserIdCreated(Long userId) {
		this.userIdCreated = userId;
	}
	
	@Transient
	public String getEmojiCode() {
		if (emoji!=null) {
			return emoji.getHtmlCode();
		}
		return null;
	}
	
	@Transient
	public abstract String getParentSubject();
	
	@Transient
	public abstract Long getParentAuthorId();
	
	@Transient
	public abstract String getParentUri();
	
}
