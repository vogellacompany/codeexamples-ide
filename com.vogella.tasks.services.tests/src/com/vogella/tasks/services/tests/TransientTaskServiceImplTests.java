package com.vogella.tasks.services.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.e4.core.contexts.ContextInjectionFactory;
import org.eclipse.e4.core.contexts.EclipseContextFactory;
import org.eclipse.e4.core.contexts.IEclipseContext;
import org.eclipse.e4.core.services.events.IEventBroker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.osgi.service.event.EventHandler;

import com.vogella.tasks.events.TaskEventConstants;
import com.vogella.tasks.model.Task;
import com.vogella.tasks.model.TaskService;
import com.vogella.tasks.services.internal.TransientTaskServiceImpl;

class TransientTaskServiceImplTests {

	private final List<String> postedTopics = new ArrayList<>();
	private TaskService service;

	@BeforeEach
	void createService() {
		IEclipseContext context = EclipseContextFactory.create();
		context.set(IEventBroker.class, new RecordingEventBroker());
		service = ContextInjectionFactory.make(TransientTaskServiceImpl.class, context);
	}

	@Test
	@DisplayName("The service provides sample tasks")
	void providesSampleTasks() {
		assertFalse(service.getAll().isEmpty());
	}

	@Test
	@DisplayName("Changing a returned task does not change the stored task")
	void returnsCopies() {
		Task task = service.getAll().getFirst();
		String summary = task.getSummary();
		task.setSummary("Changed");
		assertEquals(summary, service.get(task.getId()).orElseThrow().getSummary());
	}

	@Test
	@DisplayName("Updating an existing task stores the change and sends an event")
	void updatesExistingTask() {
		Task task = service.getAll().getFirst();
		task.setSummary("Changed");
		assertTrue(service.update(task));
		assertEquals("Changed", service.get(task.getId()).orElseThrow().getSummary());
		assertEquals(List.of(TaskEventConstants.TOPIC_TASKS_UPDATE), postedTopics);
	}

	@Test
	@DisplayName("Updating an unknown task creates it and sends an event")
	void createsNewTask() {
		int size = service.getAll().size();
		assertTrue(service.update(new Task(-1)));
		assertEquals(size + 1, service.getAll().size());
		assertEquals(List.of(TaskEventConstants.TOPIC_TASKS_NEW), postedTopics);
	}

	@Test
	@DisplayName("Deleting a task removes it and sends an event")
	void deletesTask() {
		long id = service.getAll().getFirst().getId();
		assertTrue(service.delete(id));
		assertTrue(service.get(id).isEmpty());
		assertFalse(service.delete(id));
		assertEquals(List.of(TaskEventConstants.TOPIC_TASKS_DELETE), postedTopics);
	}

	private class RecordingEventBroker implements IEventBroker {

		@Override
		public boolean send(String topic, Object data) {
			return post(topic, data);
		}

		@Override
		public boolean post(String topic, Object data) {
			return postedTopics.add(topic);
		}

		@Override
		public boolean subscribe(String topic, EventHandler eventHandler) {
			return false;
		}

		@Override
		public boolean subscribe(String topic, String filter, EventHandler eventHandler, boolean headless) {
			return false;
		}

		@Override
		public boolean unsubscribe(EventHandler eventHandler) {
			return false;
		}
	}
}
