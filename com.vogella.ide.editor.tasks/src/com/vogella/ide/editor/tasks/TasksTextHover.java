package com.vogella.ide.editor.tasks;

import org.eclipse.core.runtime.ILog;
import org.eclipse.jface.text.BadLocationException;
import org.eclipse.jface.text.IDocument;
import org.eclipse.jface.text.IRegion;
import org.eclipse.jface.text.ITextHover;
import org.eclipse.jface.text.ITextViewer;
import org.eclipse.jface.text.Region;

public class TasksTextHover implements ITextHover {

	@Override
	public String getHoverInfo(ITextViewer textViewer, IRegion hoverRegion) {

		int offset= hoverRegion.getOffset();
		IDocument document = textViewer.getDocument();
		try {
			// just extract the full line and show as hover
			int lineNumber = document.getLineOfOffset(offset);
			IRegion lineInformation = document.getLineInformation(lineNumber);
			int length = lineInformation.getLength();
			int lineOffSet = lineInformation.getOffset();
			return document.get(lineOffSet, length);
			
		} catch (BadLocationException e) {
			ILog.get().error("Could not read the hovered line", e);
		}
		
		return "";
	}

	@Override
	public IRegion getHoverRegion(ITextViewer textViewer, int offset) {
		 return new Region(offset, 0);
	}
}