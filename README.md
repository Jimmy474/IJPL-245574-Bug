# Steps to check the bug

1. run the plugin
2. open a Markdown file
3. type "hello"
4. go to Tools -> View PSI Structure of Current File...
5. in the opened window click on "hello"
6. check the PSI Tree, if it shows that the text PSI element is the child of `ASTWrapperPsiElement(Markdown:Markdown:CUSTOM_TYPE)` then our custom type is successfully applied
7. now close the PSI structure window and open split mode (Editor and Preview mode from the top right corner)
8. if the hello doesn't appear as "Red" text and doesn't have "Blue" background, then it's the proof of bug that even though we can defined a custom `GeneratingProvider` 
at line `52` of file [CustomSequentialParser.kt](src/main/kotlin/com/github/jimmy474/ijpl245574bug/CustomSequentialParser.kt)

# Steps for additional Proof

1. put a debug point at line `54` in file [CustomSequentialParser.kt](src/main/kotlin/com/github/jimmy474/ijpl245574bug/CustomSequentialParser.kt)
2. run the plugin in debug mode.
3. open a Markdown file
4. type "hello"
5. open split mode (Editor and Preview mode from the top right corner)
6. if the debug point is not hit, then its proof that the generating provider is not used.