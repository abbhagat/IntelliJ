To install dependency for a project.

Create a file requirement.txt inside the project

spring-boot-version=4.0.2
lombok=6.3.0

From Claude Terminal press (Shift + !) to navigate to Terminal mode.

From the terminal execute the command -> pip install -r requirements.txt

Run the bash command within the Claude Terminal only so that whatever prompt you give becomes a part of the Claude Conversation.

Ask what libraries were installed ? Claude will answer it else it will not have an answer if u install it from diff terminal window.

Git Commands:-

git init
git add README.md
git commit -m "first commit"
git branch -M main
git remote add origin https://github.com/campusx-official/spendly.git
git push -u origin main


Ask these question from Claude

1. What does this project do ?
2. What Tech Stack does this project use ?
3. Explain the project structure to me ?

To view all Claude conversation : claude -r

To resume a Claude Session : claude -resume ${sessionID}

Best Practise :-

1. Create a session for a new feature so that Context window doesn't mix up.
2. Name your session immediately. /rename ${name}
3. Use /btw for quick questions.  --> does not become a part of Claude Conversation/Context. To ask any question not related to context.
4. Export a session before a big refactor.
   /export ${file.md} -> creates a md file that contains all conversation that you did with claude as part of that session.
   I can modify the file.md and then provide this file as context to the Claude and get the code generated.
5. Commit frequently within a session.

To rename a session : /rename ${session_name}

/logout -> End the conversation and log out

To login to Claude : /claude or /login

To select models

/model : Prefer Opus Model for Claude.

/extra-usage -> Top up Recharge once u exceed the usage limit

/stats -> Tells abt the status of the command and usage for Claude.

/insights -> Detailed Report about the usage of Claude. Generates html file report.html. Usage Pattern.

/config -> 

/permission -> allows permission to Claude.

Claude has read/write/bash tools. With the help of MCP you can add your own tools.

When prompted everytime for permission use /permission

Permissions: 
Allow      : Claude will always use that tool
Ask        : Claude will always ask before using that tool  
Deny       : Claude will never use that tool
Workspace  : Claude will read files in the workspace and can make edits when auto accept edit is on.

Add a new rule under specific tab.

Where should the rule be saved ?
There are 3 options

1. Project Settings (Local) -> Saved in .claude/settings.local.json -> Bash(git init)
2. Project Settings         -> Saved in .claude/settings.json       -> Can be used by anyone who uses this project
3. User    Settings         -> Saved in ~/.claude/settings.json     -> Can be used by anyone in any project for that particular device.

   To allow a bash command in Claude : -> Bash(git init)

   settings.local.json
    {
        "permissions": {
           "allow": [
               "WebSearch"
               "Bash(git init)"
            ]
        }

    }

/voice     To turn on the voice mode. Press SPACE button and then "speak up your command".
/voice off To turn off the voice mode.

1. /rename landing page improvement.

Steps to write an effective prompt.

1. Write it in plain text the requirement and then pass that text to claude to refine it.
2. If you refer to a file specify it with @{complete-file-path}. You need to tell claude to which file you want to make change.
3. Explain in details the functionality that you want to build.
4. Do not modify any other functionality or business logic. Make sure the existing flow is unaffected.
5. 