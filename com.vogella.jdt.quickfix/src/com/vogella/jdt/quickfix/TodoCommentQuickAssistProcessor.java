package com.vogella.jdt.quickfix;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.eclipse.core.runtime.CoreException;
import org.eclipse.jdt.ui.text.java.IInvocationContext;
import org.eclipse.jdt.ui.text.java.IJavaCompletionProposal;
import org.eclipse.jdt.ui.text.java.IProblemLocation;
import org.eclipse.jdt.ui.text.java.IQuickAssistProcessor;
import org.eclipse.jface.text.BadLocationException;
import org.eclipse.jface.text.Document;
import org.eclipse.jface.text.IDocument;
import org.eclipse.jface.text.IRegion;
import org.eclipse.jface.text.contentassist.IContextInformation;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.Point;
import org.eclipse.ui.PlatformUI;

import com.vogella.tasks.model.Task;
import com.vogella.tasks.model.TaskService;

/**
 * Offers to create a task from the TODO comment in the selected line.
 */
public class TodoCommentQuickAssistProcessor implements IQuickAssistProcessor {

	private static final Pattern TODO_COMMENT = Pattern.compile("(?://|\\*).*?\\bTODO\\b[:\\s]*(.+?)\\s*(?:\\*/\\s*)?$");

	@Override
	public boolean hasAssists(IInvocationContext context) throws CoreException {
		return findTodo(context).isPresent();
	}

	@Override
	public IJavaCompletionProposal[] getAssists(IInvocationContext context, IProblemLocation[] locations)
			throws CoreException {
		return findTodo(context).map(CreateTaskProposal::new).stream().toArray(IJavaCompletionProposal[]::new);
	}

	private static Optional<String> findTodo(IInvocationContext context) throws CoreException {
		IDocument document = new Document(context.getCompilationUnit().getSource());
		try {
			IRegion line = document.getLineInformationOfOffset(context.getSelectionOffset());
			Matcher matcher = TODO_COMMENT.matcher(document.get(line.getOffset(), line.getLength()));
			return matcher.find() ? Optional.of(matcher.group(1)) : Optional.empty();
		} catch (BadLocationException e) {
			return Optional.empty();
		}
	}

	private record CreateTaskProposal(String summary) implements IJavaCompletionProposal {

		@Override
		public void apply(IDocument document) {
			TaskService taskService = PlatformUI.getWorkbench().getService(TaskService.class);
			if (taskService != null) {
				// use -1 to indicate a not existing id
				Task task = new Task(-1);
				task.setSummary(summary);
				taskService.update(task);
			}
		}

		@Override
		public String getDisplayString() {
			return "Create task '" + summary + "'";
		}

		@Override
		public String getAdditionalProposalInfo() {
			return "Adds the TODO comment to the list of tasks";
		}

		@Override
		public int getRelevance() {
			return 10;
		}

		@Override
		public Point getSelection(IDocument document) {
			return null;
		}

		@Override
		public Image getImage() {
			return null;
		}

		@Override
		public IContextInformation getContextInformation() {
			return null;
		}
	}
}
