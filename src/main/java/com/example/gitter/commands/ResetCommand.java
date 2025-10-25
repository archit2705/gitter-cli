package com.example.gitter.commands;

import com.example.gitter.service.ResetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Command implementation for resetting the current branch to a specific commit.
 * Moves the current branch (HEAD) to a different commit.
 */
@Component
public class ResetCommand implements GitterCommand {

    @Autowired
    private ResetService resetService;

    @Override
    public void execute(String[] args) throws Exception {
        if (args.length < 2) {
            throw new IllegalArgumentException("Usage: gitter reset HEAD~<int>");
        }

        String headReference = args[1];
        resetService.reset(headReference);
    }

    @Override
    public String help() {
        return "Reset the current branch to a previous commit.\n" +
                "Usage: gitter reset HEAD~<int>\n" +
                "\n" +
                "Examples:\n" +
                "  gitter reset HEAD~1    # Reset to previous commit\n" +
                "  gitter reset HEAD~2    # Reset to 2 commits ago\n" +
                "  gitter reset HEAD~3    # Reset to 3 commits ago\n" +
                "\n" +
                "Notes:\n" +
                "  - This moves your current branch back N commits\n" +
                "  - HEAD~1 means the previous commit, HEAD~2 means 2 commits ago, etc.\n" +
                "  - This operation updates the branch reference but doesn't restore files\n" +
                "  - Use 'gitter checkout' to switch branches and restore files";
    }
}
