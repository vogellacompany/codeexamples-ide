package com.vogella.resources;

import java.net.URL;
import java.nio.charset.StandardCharsets;

import org.eclipse.core.resources.IContainer;
import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.IWorkspace;
import org.eclipse.core.resources.IWorkspaceRoot;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.FileLocator;
import org.eclipse.core.runtime.IPath;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.jobs.Job;
import org.eclipse.jface.resource.ImageDescriptor;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.wizard.Wizard;
import org.eclipse.ui.INewWizard;
import org.eclipse.ui.IWorkbench;
import org.eclipse.ui.dialogs.WizardNewProjectCreationPage;
import org.osgi.framework.Bundle;
import org.osgi.framework.FrameworkUtil;

public class NewTodoProjectWizard extends Wizard implements INewWizard {

    private WizardNewProjectCreationPage projectCreationPage;

    public NewTodoProjectWizard() {
        setWindowTitle("New project for task");
        Bundle bundle = FrameworkUtil.getBundle(getClass());
        URL find = FileLocator.find(bundle, IPath.fromOSString("icons/vogella48.jpg"), null);
        setDefaultPageImageDescriptor(ImageDescriptor.createFromURL(find));
    }

    @Override
    public void init(IWorkbench workbench, IStructuredSelection selection) {
    }

    @Override
    public void addPages() {
        // Reuse the WizardNewProjectCreationPage from org.eclipse.ui.ide
        projectCreationPage = new WizardNewProjectCreationPage("New task project");
        projectCreationPage.setTitle("Create a tasks project");
        projectCreationPage.setDescription("Creates a general project with *.tasks files.");
        addPage(projectCreationPage);
    }

    @Override
    public boolean performFinish() {
        String projectName = projectCreationPage.getProjectName();
        Job projectCreationJob = Job.create("Creating new tasks project", monitor -> {
            IWorkspace workspace = ResourcesPlugin.getWorkspace();
            IWorkspaceRoot root = workspace.getRoot();
            IProject project = root.getProject(projectName);
            if(!project.exists()) {
                project.create(monitor);
                project.open(monitor);

                createTaskFile(project, "Training.tasks", "1", "Book the venue", "", monitor);
                createTaskFile(project, "Training2.tasks", "2", "Send the invitations", "Training.tasks", monitor);
            }
        });
        projectCreationJob.schedule();

        return true;
    }

    private void createTaskFile(IContainer container, String fileName, String id, String summary, String dependent, IProgressMonitor monitor) throws CoreException {
        IFile todoFile = container.getFile(IPath.fromOSString(fileName));
        String content = """
                ID: %s
                Summary: %s
                Dependent: %s""".formatted(id, summary, dependent);
        todoFile.create(content.getBytes(StandardCharsets.UTF_8), IResource.NONE, monitor);
    }

}

