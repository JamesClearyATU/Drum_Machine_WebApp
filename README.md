# Drum Machine App

This is a Drum Machine app I made using Java Swing for my fourth-year DevOps CA at ATU.

The idea was to make a simple app that works, while also using the different DevOps tools we learned about in class.

## What I Made

I made a Drum Machine with six sounds: Kick, Snare, Hi-Hat, Clap, Tom and Cymbal.

You can click the pads or use the keyboard to play the sounds. I also added a volume slider, a Reset button and a label that shows the last sound played.

I am a drummer myself, so I changed the layout of the pads to make it a bit more like a real drum kit. I also made the window resizable so everything would still fit properly.

## DevOps Tools I Used

### GitHub Issues and Projects

I used GitHub Issues to make a list of the different things I needed to do. I added them to my GitHub Project so I could keep track of what was done and what I still had left.

This helped me organise the work instead of trying to do everything at once.

### Branches and Pull Requests

When I was adding something new, I made a separate branch for it. Once I had it working, I pushed it to GitHub and made a pull request.

I checked the tests before merging it into the main branch. I did this so I would not accidentally break the working version of the app.

### Maven and JUnit

I used Maven to build the app and run my tests. I wrote six JUnit tests to check the drum pads and sound files.

Whenever I added something new, I ran the tests again to make sure the app was still working.

### GitHub Actions

I set up GitHub Actions to run my Maven tests and builds automatically.

This was handy because GitHub would check my code when I opened a pull request. If something failed, I could fix it before merging.

### Logging and Code Checks

I added logging so I could see when a drum sound was played and if something went wrong.

I also used Checkstyle, Google Java Format and Super-Linter to check my code.

I had a few problems with Super-Linter because some of my Java code was not formatted correctly. I had to fix the formatting and push the changes again to get the checks passing.

### Security

I turned on secret scanning and Dependabot in GitHub. I also added a SECURITY.md file and an SBOM.

I did this because security was another part of the CA, and it showed me some of the ways GitHub can help spot security problems.

## Running and Testing

I used Java and Maven for this project. To run the app, open DrumMachineApp.java in VS Code and run the main method.

I used mvn clean test to run my six JUnit tests and mvn clean package to build the project.

## Links

- [GitHub Repository](https://github.com/JamesClearyATU/Drum_Machine_WebApp)
- [GitHub Project](https://github.com/users/JamesClearyATU/projects/2)