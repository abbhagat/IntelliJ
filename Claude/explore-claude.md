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

Context is all the information available to understand the problem properly.
Claude will look for past chats/ codebase/ jira issues / slack/ prev AI chats.

Context Window :- max amount of information that model can hold at once.

OPUS   -> 1M Tokens
Sonnet -> 200k Tokens

Divide the give task into smaller subtask and then make the AI write the code to prevent token usage.

If you want to develop 5 features, create 5 different sessions to minimize the token cost. Response quality degrades as the context windows grows.

Auto Compaction triggers when the context gets filled at 75-92 %

.claudeignore -> same as .gitignore


CLAUDE.md file -> the contents of the files gets loaded on every conversation or context created.
                  this file resides in the project directory.
                  You can specify the project details, coding convention, DB details, MQ Details

to create CLAUDE.md file -> /init  max 200 lines

What programmers have to write :- workflows/constraints/DB Connection/What to avoid/ Rules to follow/deployment target/naming convention

Contents :- 

1. A short description of the project so Claude can immediately understand what it is building or modifying.
2. Explain the project architecture :-
   1. Router lives in /routers
   2. Service lives lin /service
3. Code Style - Use Java for coding language and hints. Keep functions small and focussed.
4. Sonar Rules
5. Constraints - Use Fast API for APIs, Use pydantic for validation, Do not introduce new dependency unless necessary
6. Commands:- List exact commands to be used
   1. Install Dependencies : pip install -r Requirements.txt
   2. Build Project : mvn clean install
   3. Run Dev Server : java -jar myapp.jar --server.port=8081
7. Critical Rules - Highlight critical warnings, edge case and things to avoid.
   1. Don't generate PK yourself.
   2. Don't modify file under directory /service
   3. Don't modify file ABC.java
8. Use @ imports to reference external docs
   ## API Conventions
   See @docs/api-guidelines.md

Treat CLAUDE.md file is a living document. Always modify and keep it upto date.

If Claude is doing mistake repeatedly correct once then codify it means tell him to pu tit in CLAUDE.md file.

Claude Auto Memory :- It is a persistent directory where Claude records learnings, patterns and insights as it works.
                      When it discovers something new it saves that to auto memory.
                      So from next session it already knows. No more repeating yourself.

                      For ex: If i use currency as INR it will save it in memory.md
                      ~./.claude/projects/<project>/memory/
                      Project uses IST timezone.

                      Top 200 lines are loaded in context. If lines > 200 optimize it.

CLAUDE.md and Memory.md both are same for Claude code. 

Memory.md is created by Claude. User can also create memory.
Based on our discussion update the memory.md file. Use INR for currency and not USD.

Basic Structure of Spec Documents

1. Problem Statement
2. Functional Requirements
3. API Contracts(input, output,data shapes)
4. Input Output Behaviour
5. Constraints
6. Validations
7. Edge Cases and Error Handling
8. Acceptance Criteria
   9. Tech stack to be used

                                                 Spec Drive WorkFlow 

                         Spec  -> Review -> Design -> Review -> Tasks -> Build -> Validate
                      [What & Why]                              (JIRA)