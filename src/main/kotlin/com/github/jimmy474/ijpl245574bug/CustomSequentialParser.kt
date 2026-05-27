package com.github.jimmy474.ijpl245574bug

import com.intellij.psi.FileViewProvider
import org.intellij.markdown.IElementType
import org.intellij.markdown.MarkdownElementType
import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.ast.getTextInNode
import org.intellij.markdown.flavours.MarkdownFlavourDescriptor
import org.intellij.markdown.html.GeneratingProvider
import org.intellij.markdown.html.HtmlGenerator
import org.intellij.markdown.parser.LinkMap
import org.intellij.markdown.parser.sequentialparsers.RangesListBuilder
import org.intellij.markdown.parser.sequentialparsers.SequentialParser
import org.intellij.markdown.parser.sequentialparsers.SequentialParserManager
import org.intellij.markdown.parser.sequentialparsers.TokensCache
import org.intellij.plugins.markdown.lang.parser.MarkdownDefaultFlavour
import org.intellij.plugins.markdown.lang.parser.MarkdownFlavourProvider
import java.net.URI

val CUSTOM_TYPE: IElementType = MarkdownElementType("CUSTOM_TYPE")

class CustomSequentialParser : SequentialParser {
    override fun parse(tokens: TokensCache, rangesToGlue: List<IntRange>): SequentialParser.ParsingResult {
        val result = SequentialParser.ParsingResultBuilder()
        val delegateIndices = RangesListBuilder()
        var iterator: TokensCache.Iterator = tokens.RangesListIterator(rangesToGlue)

        while(iterator.type != null){
            if(iterator.type == MarkdownTokenTypes.TEXT){
                result.withNode(SequentialParser.Node(iterator.index..iterator.index + 1, CUSTOM_TYPE))
            }
            delegateIndices.put(iterator.index)
            iterator = iterator.advance()
        }

        return result.withFurtherProcessing(delegateIndices.get())
    }
}

class CustomMarkdownFlavour: MarkdownFlavourProvider {
    override fun provideFlavour(viewProvider: FileViewProvider): MarkdownFlavourDescriptor = object : MarkdownDefaultFlavour() {
        val parserManager = super.sequentialParserManager
        override val sequentialParserManager: SequentialParserManager = object : SequentialParserManager() {
            override fun getParserSequence(): List<SequentialParser> {
                return listOf(CustomSequentialParser()) + parserManager.getParserSequence()
            }
        }

        override fun createHtmlGeneratingProviders(linkMap: LinkMap, baseURI: URI?): Map<IElementType, GeneratingProvider> {
            return super.createHtmlGeneratingProviders(linkMap, baseURI) + hashMapOf(
                CUSTOM_TYPE to object : GeneratingProvider {
                    override fun processNode(visitor: HtmlGenerator.HtmlGeneratingVisitor, text: String, node: ASTNode) {
                        val inlineStyle = "color: #ff0000; background-color: #0000ff;"
                        visitor.consumeTagOpen(node, "span", "style=\"$inlineStyle\"")
                        visitor.consumeHtml(node.getTextInNode(text).toString())
                        visitor.consumeTagClose("span")
                    }
                }
            )
        }
    }
}