Firstly, this program only works on versions of java newer than 68.0, make sure you have java updated.

In order to be able to BOTH the main cardgame and the tests you need to make sure to be in directory:
~/cardgame/cardgame 
this can be done with the simple command,

cd ~/######/cardgame/cardgame

RUNNING CARDGAME:
java -cp bin cardgame.CardGame

RUNNING TESTS:
The tests are code using maven so they can be ran using (this obviously requires maven to be installed):
mvn test

to download maven,
Windows: winget install Apache.Maven
Linux (ubuntu): sudo apt update
                sudo apt install maven
MacOS: /bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"
        brew install maven

Then type this to confirm that maven has been dowloaded,
mvn -version


Alternatively, the tests can be ran through your IDE,
for example, I use vs code and can test through a 'Testing' side icon.