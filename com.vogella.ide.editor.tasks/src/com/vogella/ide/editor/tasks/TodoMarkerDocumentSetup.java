package com.vogella.ide.editor.tasks;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.eclipse.core.filebuffers.FileBuffers;
import org.eclipse.core.filebuffers.IDocumentSetupParticipant;
import org.eclipse.core.filebuffers.ITextFileBuffer;
import org.eclipse.core.filebuffers.ITextFileBufferManager;
import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IMarker;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.ICoreRunnable;
import org.eclipse.core.runtime.jobs.Job;
import org.eclipse.jface.text.DocumentEvent;
import org.eclipse.jface.text.IDocument;
import org.eclipse.jface.text.IDocumentListener;

public class TodoMarkerDocumentSetup implements IDocumentSetupParticipant {

	private static final String TODO_PROPERTY = "todoProperty";

	@Override
	public void setup(IDocument document) {
		document.addDocumentListener(new IDocumentListener() {

			private Job markerJob;

			@Override
			public void documentChanged(DocumentEvent event) {
				IFile file = getFile(event.getDocument());

				if (file != null) {
					String text = event.getDocument().get(); // snapshot, the job runs later
					if (markerJob != null) {
						markerJob.cancel();
					}
					markerJob = Job.create("Adding Marker", (ICoreRunnable) _ -> createMarker(text, file));
					markerJob.setUser(false);
					markerJob.setPriority(Job.DECORATE);
					// set a delay before reacting to user action to handle continuous typing
					markerJob.schedule(500);
				}
			}


			@Override
			public void documentAboutToBeChanged(DocumentEvent event) {
				// not needed
			}
		});
	}

	// the document belongs to a file buffer, the active editor may show another file
	private IFile getFile(IDocument document) {
		ITextFileBuffer buffer = ITextFileBufferManager.DEFAULT.getTextFileBuffer(document);
		if (buffer == null || buffer.getLocation() == null) {
			return null;
		}
		return FileBuffers.getWorkspaceFileAtLocation(buffer.getLocation());
	}

	private void createMarker(String docText, IResource adapter) throws CoreException {
		List<IMarker> markers = Arrays.asList(adapter.findMarkers(IMarker.PROBLEM, true, IResource.DEPTH_INFINITE));
		for (String todoProperty : TodoPropertiesContentAssistProcessor.PROPOSALS) {
			Optional<IMarker> findAny = markers.stream()
					.filter(m -> todoProperty.equals(m.getAttribute(TODO_PROPERTY, ""))).findAny();
			if (docText.contains(todoProperty) && findAny.isPresent()) {
				findAny.get().delete();
			} else if (!docText.contains(todoProperty) && !findAny.isPresent()) {
				IMarker marker = adapter.createMarker(IMarker.PROBLEM);
				marker.setAttribute(IMarker.MESSAGE, todoProperty + " property is not set");
				marker.setAttribute(IMarker.SEVERITY, IMarker.SEVERITY_INFO);
				marker.setAttribute(IMarker.LOCATION, "Missing line");
				marker.setAttribute(TODO_PROPERTY, todoProperty);
				marker.setAttribute(IMarker.LINE_NUMBER, 1);
			}
		}
	}

}
