package com.vogella.ide.editor.tasks;

import java.util.Arrays;

import org.eclipse.core.resources.IMarker;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.runtime.Adapters;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.ILog;
import org.eclipse.jface.text.IDocument;
import org.eclipse.jface.text.TextUtilities;
import org.eclipse.jface.text.contentassist.CompletionProposal;
import org.eclipse.jface.text.contentassist.ICompletionProposal;
import org.eclipse.jface.text.quickassist.IQuickAssistInvocationContext;
import org.eclipse.jface.text.quickassist.IQuickAssistProcessor;
import org.eclipse.jface.text.source.Annotation;
import org.eclipse.ui.IEditorPart;
import org.eclipse.ui.texteditor.MarkerAnnotation;

/**
 * Offers to add the properties which TodoMarkerDocumentSetup reports as missing.
 */
public class TodoQuickAssistProcessor implements IQuickAssistProcessor {

	private static final String TODO_PROPERTY = "todoProperty";

	@Override
	public boolean canAssist(IQuickAssistInvocationContext context) {
		return true;
	}

	@Override
	public boolean canFix(Annotation annotation) {
		return annotation instanceof MarkerAnnotation markerAnnotation
				&& !getMissingProperty(markerAnnotation.getMarker()).isEmpty();
	}

	@Override
	public ICompletionProposal[] computeQuickAssistProposals(IQuickAssistInvocationContext context) {
		IEditorPart editor = Util.getActiveEditor();
		IResource resource = editor == null ? null : Adapters.adapt(editor.getEditorInput(), IResource.class);
		if (resource == null) {
			return new ICompletionProposal[0];
		}
		IDocument document = context.getSourceViewer().getDocument();
		String text = document.get();
		try {
			return Arrays.stream(resource.findMarkers(IMarker.PROBLEM, true, IResource.DEPTH_ZERO))
					.map(TodoQuickAssistProcessor::getMissingProperty)
					// the markers are updated with a delay, so check the current text
					.filter(property -> !property.isEmpty() && !text.contains(property))
					.map(property -> createProposal(document, property))
					.toArray(ICompletionProposal[]::new);
		} catch (CoreException e) {
			ILog.get().error("Could not read the markers of " + resource.getName(), e);
			return new ICompletionProposal[0];
		}
	}

	@Override
	public String getErrorMessage() {
		return null;
	}

	private static String getMissingProperty(IMarker marker) {
		return marker.getAttribute(TODO_PROPERTY, "");
	}

	private static ICompletionProposal createProposal(IDocument document, String property) {
		String text = document.get();
		boolean needsNewLine = !text.isEmpty() && !text.endsWith("\n") && !text.endsWith("\r");
		String insertion = (needsNewLine ? TextUtilities.getDefaultLineDelimiter(document) : "") + property + " ";
		return new CompletionProposal(insertion, text.length(), 0, insertion.length(), null,
				"Add missing property " + property, null, null);
	}
}
