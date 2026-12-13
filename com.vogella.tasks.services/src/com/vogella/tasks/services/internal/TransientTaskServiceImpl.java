package com.vogella.tasks.services.internal;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import org.eclipse.e4.core.services.events.IEventBroker;

import com.vogella.tasks.events.TaskEventConstants;
import com.vogella.tasks.model.Task;
import com.vogella.tasks.model.TaskService;

import jakarta.inject.Inject;

public class TransientTaskServiceImpl implements TaskService {

	@Inject
	private IEventBroker broker;

	private static AtomicInteger current = new AtomicInteger(1);
	private List<Task> tasks;

	public TransientTaskServiceImpl() {
		tasks = createTestData();
	}

	@Override
	public void consume(Consumer<List<Task>> taskConsumer) {
		// always pass a new copy of the data
		taskConsumer.accept(tasks.stream().map(Task::copy).toList());
	}

	// create or update an existing instance of object
	@Override
	public synchronized boolean update(Task newTask) {
		// hold the Optional object as reference to determine, if the object is
		// newly created or not
		Optional<Task> taskOptional = findById(newTask.getId());

		// get the actual object or create a new one
		Task task = taskOptional.orElseGet(() -> new Task(current.getAndIncrement()));
		task.setSummary(newTask.getSummary());
		task.setDescription(newTask.getDescription());
		task.setDone(newTask.isDone());
		task.setDueDate(newTask.getDueDate());

		if (!taskOptional.isPresent()) {
			tasks.add(task);
			broker.post(TaskEventConstants.TOPIC_TASKS_NEW, Map.of(TaskEventConstants.TOPIC_TASKS,
					TaskEventConstants.TOPIC_TASKS_NEW, Task.FIELD_ID, task.getId()));
		} else {
			broker.post(TaskEventConstants.TOPIC_TASKS_UPDATE, Map.of(TaskEventConstants.TOPIC_TASKS,
					TaskEventConstants.TOPIC_TASKS_UPDATE, Task.FIELD_ID, task.getId()));
		}
		return true;
	}

	@Override
	public Optional<Task> get(long id) {
		return findById(id).map(Task::copy);
	}

	@Override
	public boolean delete(long id) {
		Optional<Task> deletedTask = findById(id);
		deletedTask.ifPresent(t -> {
			tasks.remove(t);
			broker.post(TaskEventConstants.TOPIC_TASKS_DELETE, Map.of(TaskEventConstants.TOPIC_TASKS,
					TaskEventConstants.TOPIC_TASKS_DELETE, Task.FIELD_ID, t.getId()));
		});

		return deletedTask.isPresent();
	}

	// Example data, change if you like
	private List<Task> createTestData() {
		List<Task> list = List.of(
				create("Book the venue", "Space for 50 guests and a stage"),
				create("Send the invitations", "Committers, users and friends"),
				create("Order the pizza", "Include vegetarian options"),
				create("Bake the Eclipse cake", "With a moon on top"),
				create("Prepare the demo", "Show the new tasks editor"),
				create("Record the demo video", "Backup for the live demo"),
				create("Create the playlist", "No elevator music"),
				create("Design the stickers", "One for every laptop"),
				create("Check the projector", "Bring a spare cable"),
				create("Thank the contributors", "Mention everyone by name"));
		return new ArrayList<>(list);
	}

	private Task create(String summary, String description) {
		return new Task(current.getAndIncrement(), summary, description, false,
				LocalDate.now().plusDays(current.longValue()));
	}

	private Optional<Task> findById(long id) {
		return tasks.stream().filter(t -> t.getId() == id).findAny();
	}

	@Override
	public List<Task> getAll() {
		return tasks.stream().map(Task::copy).toList();
	}

}
