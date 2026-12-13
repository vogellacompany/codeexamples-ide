package com.vogella.ide.editor.tasks.hyperlink;

import static com.vogella.ide.editor.tasks.Util.getActiveEditor;

import java.util.Arrays;

import org.eclipse.core.resources.IContainer;
import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.ILog;
import org.eclipse.jface.text.BadLocationException;
import org.eclipse.jface.text.IDocument;
import org.eclipse.jface.text.IRegion;
import org.eclipse.jface.text.ITextViewer;
import org.eclipse.jface.text.Region;
import org.eclipse.jface.text.hyperlink.AbstractHyperlinkDetector;
import org.eclipse.jface.text.hyperlink.IHyperlink;
import org.eclipse.ui.IEditorInput;
import org.eclipse.ui.IEditorPart;

public class DependentTodoHyperlinkDetector extends AbstractHyperlinkDetector {

	private static final String DEPENDENT_PROPERTY = "Dependent:";

	@Override
	public IHyperlink[] detectHyperlinks(ITextViewer textViewer, IRegion region, boolean canShowMultipleHyperlinks) {
		IDocument document = textViewer.getDocument();

		IEditorPart activeEditor = getActiveEditor();
		if (activeEditor != null) {
			IEditorInput editorInput = activeEditor.getEditorInput();
			IResource adapter = editorInput.getAdapter(IResource.class);
			if (adapter == null) {
				// file outside the workspace
				return null;
			}
			IContainer parent = adapter.getParent();
			try {
				int offset = region.getOffset();

				IRegion lineInformationOfOffset = document.getLineInformationOfOffset(offset);
				String lineContent = document.get(lineInformationOfOffset.getOffset(),
						lineInformationOfOffset.getLength());

				// hyperlinks are only offered in the dependent line
				if (lineContent.startsWith(DEPENDENT_PROPERTY)) {
					String dependentResourceName = lineContent.substring(DEPENDENT_PROPERTY.length()).trim();

					Region targetRegion = new Region(lineInformationOfOffset.getOffset() + DEPENDENT_PROPERTY.length(),
							lineInformationOfOffset.getLength() - DEPENDENT_PROPERTY.length());

					IResource[] members = parent.members();

					// link to the sibling file named in the dependent line
					IHyperlink[] hyperlinks = Arrays.stream(members)
							.filter(res -> res instanceof IFile && dependentResourceName.equals(res.getName()))
							.map(res -> new ResourceHyperlink(targetRegion, res.getName(), (IFile) res))
							.toArray(IHyperlink[]::new);
					if (hyperlinks.length > 0) {
						return hyperlinks;
					}
				}
			} catch (CoreException | BadLocationException e) {
				ILog.get().error("Could not determine the dependent tasks file", e);
			}
		}
		// the contract allows only null or a non-empty array
		return null;
	}
}
