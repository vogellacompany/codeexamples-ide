package com.vogella.ide.editor.tasks;

import java.util.stream.Stream;

import org.eclipse.jface.text.BadLocationException;
import org.eclipse.jface.text.IDocument;
import org.eclipse.jface.text.ITextViewer;
import org.eclipse.jface.text.contentassist.CompletionProposal;
import org.eclipse.jface.text.contentassist.ICompletionProposal;
import org.eclipse.jface.text.contentassist.IContentAssistProcessor;
import org.eclipse.jface.text.contentassist.IContextInformation;
import org.eclipse.jface.text.contentassist.IContextInformationValidator;

public class SimpleContentAssists implements IContentAssistProcessor {


	@Override
	public ICompletionProposal[] computeCompletionProposals(ITextViewer viewer, int offset) {
		IDocument document = viewer.getDocument();
		try {
			int lineOffset = document.getLineInformationOfOffset(offset).getOffset();
			String lineStart = document.get(lineOffset, offset - lineOffset);
			// values are only offered directly after the key
			if (!"Done:".equals(lineStart.strip())) {
				return new ICompletionProposal[0];
			}
		} catch (BadLocationException e) {
			return new ICompletionProposal[0];
		}
		return Stream.of("true", "false")
				.map(value -> new CompletionProposal(value, offset, 0, value.length()))
				.toArray(ICompletionProposal[]::new);
	}
	@Override
	public IContextInformation[] computeContextInformation(ITextViewer viewer, int offset) {
		return null;
	}

	@Override
	public char[] getCompletionProposalAutoActivationCharacters() {
		return null;
	}

	@Override
	public char[] getContextInformationAutoActivationCharacters() {
		return null;
	}

	@Override
	public String getErrorMessage() {
		return null;
	}

	@Override
	public IContextInformationValidator getContextInformationValidator() {
		return null;
	}

}
