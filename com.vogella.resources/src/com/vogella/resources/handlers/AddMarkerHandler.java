package com.vogella.resources.handlers;

import jakarta.inject.Named;

import org.eclipse.core.resources.IMarker;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.runtime.Adapters;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.ILog;
import org.eclipse.e4.core.di.annotations.Execute;
import org.eclipse.e4.ui.services.IServiceConstants;
import org.eclipse.jface.viewers.IStructuredSelection;

public class AddMarkerHandler {

	@Execute
	public void execute(@Named(IServiceConstants.ACTIVE_SELECTION) IStructuredSelection selection) {

		if (selection == null || selection.isEmpty()) {
			return;
		}

		Object firstElement = selection.getFirstElement();
		IResource resource = Adapters.adapt(firstElement, IResource.class);

		if (resource != null) {
			writeMarkers(resource);
		}
	}

	private void writeMarkers(IResource resource) {
		try {
			IMarker marker = resource.createMarker(IMarker.TASK);
			marker.setAttribute(IMarker.MESSAGE, "This is a task");
			marker.setAttribute(IMarker.PRIORITY, IMarker.PRIORITY_HIGH);
		} catch (CoreException e) {
			ILog.get().error("Could not create a marker for " + resource.getName(), e);
		}
	}

}
