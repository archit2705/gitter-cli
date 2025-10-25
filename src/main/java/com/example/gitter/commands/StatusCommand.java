package com.example.gitter.commands;

import com.example.gitter.service.StatusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Command implementation for showing repository status.
 * Similar to 'git status' command, shows the current state of the working directory.
 */
@Component
public class StatusCommand implements GitterCommand {

    @Autowired
    private StatusService statusService;

    @Override
    public void execute(String[] args) throws Exception {
        StatusService.StatusResult status = statusService.getRepositoryStatus();

        if (status.isClean()) {
            System.out.println("nothing to commit, working tree clean");
            return;
        }

        // Display untracked files
        if (!status.getUntrackedFiles().isEmpty()) {
            System.out.println("Untracked files:");
            for (String file : status.getUntrackedFiles()) {
                System.out.println("  " + file);
            }
            System.out.println();
        }

        // Display changes to be committed
        if (!status.getChangesToBeCommitted().isEmpty()) {
            System.out.println("Changes to be committed:");
            for (String file : status.getChangesToBeCommitted()) {
                System.out.println("  " + file);
            }
            System.out.println();
        }

        // Display changes not staged for commit
        if (!status.getChangesNotStagedForCommit().isEmpty()) {
            System.out.println("Changes not staged for commit:");
            for (String file : status.getChangesNotStagedForCommit()) {
                System.out.println("  " + file);
            }
        }
    }

    @Override
    public String help() {
        return "Show the current state of the working directory.\n" +
                "Usage: gitter status\n" +
                "\n" +
                "The command displays:\n" +
                "  - Untracked files: Files not yet tracked by gitter\n" +
                "  - Changes to be committed: Files staged for the next commit\n" +
                "  - Changes not staged for commit: Modified files not yet staged\n" +
                "\n" +
                "If the working tree is clean, displays:\n" +
                "  \"nothing to commit, working tree clean\"\n" +
                "\n" +
                "Each section only appears if it contains files.";
    }
}
