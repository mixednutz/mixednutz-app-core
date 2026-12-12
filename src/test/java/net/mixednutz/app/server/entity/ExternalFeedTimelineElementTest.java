package net.mixednutz.app.server.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

import net.mixednutz.api.core.model.TimelineElement;

public class ExternalFeedTimelineElementTest {

	// Shape of a stored TweetElement (the Twitter module is no longer on the classpath)
	private static final String TWEET_JSON = "{\"providerId\":\"1001720745980915712\","
			+ "\"uri\":\"/statuses/show/1001720745980915712\","
			+ "\"url\":\"https://twitter.com/someone/status/1001720745980915712\","
			+ "\"type\":{\"name\":\"tweet\",\"namespace\":\"twitter.com\",\"id\":\"twitter_tweet\"},"
			+ "\"postedByUser\":{\"providerId\":\"41469352\",\"uri\":\"/users/show.json?screen_name=someone\","
			+ "\"url\":\"https://twitter.com/someone\",\"username\":\"@someone\",\"displayName\":\"Someone\","
			+ "\"avatar\":{\"src\":\"http://example.com/a.png\",\"alt\":\"avatar\"},\"private\":false},"
			+ "\"postedOnDate\":\"2021-04-09T22:56:43Z\",\"paginationId\":\"1380655946855297027\","
			+ "\"description\":\"RT something\",\"retweetCount\":3}";

	private static final String MISSING_CLASS = "net.mixednutz.api.twitter.model.TweetElement";

	@Test
	public void missingElementClass_fallsBackToTimelineElement() {
		assertSame(TimelineElement.class, ExternalFeedTimelineElement.fromClassName(MISSING_CLASS));
		// Repeated lookups (one per loaded row) keep falling back
		assertSame(TimelineElement.class, ExternalFeedTimelineElement.fromClassName(MISSING_CLASS));
	}

	@Test
	public void missingElementClass_stillReadsAuthor() {
		ExternalFeedTimelineElement element = new ExternalFeedTimelineElement();
		element.setElementClassName(MISSING_CLASS);
		element.setElementJson(TWEET_JSON);

		element.deserializeElement();

		assertSame(TimelineElement.class, element.getElementClass());
		assertEquals("@someone", element.getPostedByUser().getUsername());
	}

	@Test
	public void presentElementClass_isUsed() {
		assertSame(TimelineElement.class, ExternalFeedTimelineElement.fromClassName(TimelineElement.class.getName()));
	}

}
