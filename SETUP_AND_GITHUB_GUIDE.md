# GitHub Setup and Group Workflow

This folder is the complete repository root. Create the remote repository first, then upload this folder's contents (the files inside it, not an extra enclosing `GitHub` directory). Keep the repository private unless the instructor specifically requires public access. The cleaned TSV is included under `data/` and is under GitHub's per-file browser upload limit.

## 1. Create the shared repository

1. Sign in to GitHub and choose **New repository**.
2. Use a clear name such as `six-degrees-explorer` and add a short description.
3. Choose **Private** for a class team repository unless your instructor asks for public visibility.
4. Leave **Add a README**, `.gitignore`, and license unchecked. This folder already contains its README and Java `.gitignore`; starting empty avoids an initial unrelated merge conflict.
5. Create the repository and copy its HTTPS URL, such as `https://github.com/USERNAME/six-degrees-explorer.git`.

## 2. Recommended first upload (Git command line)

Install Git, open Terminal, and run these commands. Replace `USERNAME` and the repository name with the URL copied above.

```bash
cd "$HOME/Desktop/Data Structure Project/GitHub"
git init -b main
git add .
git status
git commit -m "chore: add Java project scaffold"
git remote add origin https://github.com/USERNAME/six-degrees-explorer.git
git push -u origin main
```

At `git status`, confirm that `src/`, `data/credits_clean.tsv`, the documentation, `pom.xml`, and `.gitignore` are included. Do not add the surrounding assignment PDF or original archive: they are not needed to build this repository. If Git asks you to authenticate, follow GitHub's sign-in flow or configure a personal access method; do not put passwords or tokens in the remote URL.

## 3. Invite the other three members

On the repository page, open **Settings** -> **Collaborators** -> **Add people**. Search for each teammate's GitHub username and send the invitation. Each person must accept it before pushing branches. The GitHub Docs describe this path and collaborator access for personal repositories: [Inviting collaborators](https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/repository-access-and-collaboration/inviting-collaborators-to-a-personal-repository).

## 4. Each member clones the project once

Each teammate opens a terminal in a convenient parent directory and runs:

```bash
git clone https://github.com/USERNAME/six-degrees-explorer.git
cd six-degrees-explorer
```

Use the repository URL the owner shared. Do not send credentials in chat or commit them to a file.

## 5. Work on separate branches

Before starting work, update `main` and create a branch named for the module and task. Examples:

```bash
git switch main
git pull origin main
git switch -c feature/graph-tsv-loader
```

Suggested branches: `feature/graph-tsv-loader`, `feature/search-bfs`, `feature/analysis-experiments`, and `feature/console-ui`. Work only in your assigned files where possible. Shared model or interface changes must be discussed before editing so parallel work continues to compile against the same method signatures.

Save coherent changes in small commits:

```bash
git add src/main/java/edu/sixdegrees/graph
git commit -m "feat: build actor adjacency graph"
git push -u origin feature/graph-tsv-loader
```

Commit prefixes: `feat:` for functionality, `fix:` for corrections, `docs:` for documentation, `test:` for tests, and `chore:` for setup. Stage only the files you intended to change; avoid `git add .` after unrelated work has accumulated.

## 6. Open and review a Pull Request

1. After pushing your branch, open the repository on GitHub and choose **Compare & pull request** (or **Pull requests** -> **New pull request**).
2. Set the base branch to `main` and the compare branch to your feature branch.
3. Describe the change, affected module, interface changes, and checks performed.
4. Assign at least one teammate as reviewer. The reviewer checks the diff and asks for changes or approves it.
5. Resolve review comments on the same branch, commit, and push again. The PR updates automatically.
6. After approval and compile/check review, merge the PR into `main`. Delete the feature branch on GitHub after merge if it is finished.

This branch-review-merge sequence follows GitHub's documented [GitHub flow](https://docs.github.com/en/get-started/using-github/github-flow) and [pull request instructions](https://docs.github.com/en/pull-requests/how-tos/create-pull-requests/creating-a-pull-request).

## 7. Keep everyone's copy current

After a PR is merged, each person should sync before the next task:

```bash
git switch main
git pull origin main
git switch -c feature/next-task
```

If you are already working on a branch and need changes merged to `main`, finish or commit your work first, then use:

```bash
git fetch origin
git switch main
git pull origin main
git switch your-branch-name
git merge main
```

Fix conflicts in your editor by preserving the agreed interface, then run `git add <resolved-files>` and `git commit`. Ask the owners of both conflicting modules to review any conflict that changes a shared contract. Do not resolve a conflict by blindly accepting one side.

## 8. Team rules that prevent integration problems

- Keep `main` in a compiling state; do not push directly to `main` during implementation.
- One module owner handles changes in that module; shared contracts are coordinated.
- Keep public method names, parameter names, and return types stable once implementation starts.
- A PR should focus on one module/task and avoid unrelated formatting changes.
- Reviewers verify algorithm behavior and custom data-structure requirements, not only compilation.
- Keep generated `.class` files, `target/`, IDE state, and secrets out of Git; `.gitignore` covers common build output.
- The checked-in `data/credits_clean.tsv` is the shared input. Do not independently replace it with a different dataset version.

## Browser-only upload option

For a first upload without Git installed, open the empty repository, select **Add file** -> **Upload files**, and drag the contents of this `GitHub` folder into the page. Make sure hidden `.gitignore` is included; the browser's file chooser may hide dotfiles, so drag-and-drop or the command-line method is safer. Enter `chore: add Java project scaffold` and commit to `main`. After this one-time upload, use branches and pull requests for team changes. GitHub documents the [browser upload steps and per-file limit](https://docs.github.com/en/repositories/working-with-files/managing-files/adding-a-file-to-a-repository).
