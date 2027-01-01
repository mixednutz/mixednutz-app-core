package net.mixednutz.app.server.repository;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import net.mixednutz.app.server.entity.post.AbstractNotification;

public interface PostNotificationCustomRepository {

	<N extends AbstractNotification> Iterable<N> loadNotifications(CriteriaBuilderCallback<N> callback, Class<N> entityType);
	
	public interface CriteriaBuilderCallback<N> {
		Predicate withCriteriaBuilder(CriteriaBuilder criteriaBuilder, Root<N> itemRoot);
	}
}
