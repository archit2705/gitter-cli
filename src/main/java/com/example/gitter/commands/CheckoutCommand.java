package com.example.gitter.commands;

import com.example.gitter.service.CheckoutService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * Command implementation for checking out to branches.
 * Supports checking out to existing branches or creating new branches with -b flag.
 */
@Component
public class CheckoutCommand implements GitterCommand {

    @Autowired
    private CheckoutService checkoutService;

    @Override
    public void execute(String[] args) throws Exception {
        if (args.length < 1) {
            throw new IllegalArgumentException("Usage: gitter checkout <branch-name> or gitter checkout -b <new-branch-name>");
        }

        // Check if -b flag is present
        if (args[0].equals("-b")) {
            if (args.length < 2) {
                throw new IllegalArgumentException("Usage: gitter checkout -b <new-branch-name>");
            }
            
            String newBranchName = args[1];
            checkoutService.checkoutNewBranch(newBranchName);
        } else {
            String branchName = args[0];
            checkoutService.checkoutBranch(branchName);
        }
    }

    @Override
    public String help() {
        return "Checkout to a branch or create a new branch.\n" +
                "Usage:\n" +
                "  gitter checkout <branch-name>           # Switch to existing branch\n" +
                "  gitter checkout -b <new-branch-name>    # Create and switch to new branch\n" +
                "\n" +
                "Examples:\n" +
                "  gitter checkout main                    # Switch to 'main' branch\n" +
                "  gitter checkout -b feature              # Create and switch to 'feature' branch\n" +
                "\n" +
                "Notes:\n" +
                "  - Switching to an existing branch restores files from that branch's latest commit\n" +
                "  - Creating a new branch starts from the current branch's commit\n" +
                "  - Use -b flag to create a new branch, omit it to switch to existing branch";
    }
}
