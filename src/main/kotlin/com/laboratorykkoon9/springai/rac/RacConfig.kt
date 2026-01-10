//package com.laboratorykkoon9.springai.rac
//
//import com.fasterxml.jackson.core.JsonProcessingException
//import com.fasterxml.jackson.databind.ObjectMapper
//import org.slf4j.LoggerFactory
//import org.springframework.ai.chat.model.ChatModel
//import org.springframework.ai.document.Document
//import org.springframework.ai.document.DocumentReader
//import org.springframework.ai.document.DocumentTransformer
//import org.springframework.ai.document.DocumentWriter
//import org.springframework.ai.embedding.EmbeddingModel
//import org.springframework.ai.model.transformer.KeywordMetadataEnricher
//import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor
//import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter
//import org.springframework.ai.rag.postretrieval.document.DocumentPostProcessor
//import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever
//import org.springframework.ai.reader.tika.TikaDocumentReader
//import org.springframework.ai.vectorstore.SimpleVectorStore
//import org.springframework.ai.vectorstore.VectorStore
//import org.springframework.beans.factory.annotation.Value
//import org.springframework.boot.ApplicationRunner
//import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
//import org.springframework.context.annotation.Bean
//import org.springframework.context.annotation.Configuration
//import org.springframework.core.annotation.Order
//import org.springframework.core.io.support.PathMatchingResourcePatternResolver
//import java.io.IOException
//import java.util.*
//
//
//@Configuration
//class RagConfig {
//    private val logger = LoggerFactory.getLogger(RagConfig::class.java)
//
//    @Bean
//    @Throws(IOException::class)
//    fun documentReaders(
//        @Value("\${app.rag.documents-location-pattern}")
//        documentsLocationPattern: String
//    ): List<DocumentReader> {
//        return PathMatchingResourcePatternResolver().getResources(documentsLocationPattern)
//            .map { TikaDocumentReader(it) }.toList()
//    }
//
//    // DocumentTransformer
//    @Bean
//    fun textSplitter(): DocumentTransformer {
//        return LengthTextSplitter(200, 100)
//    }
//
//    @Bean
//    fun keywordMetadataEnricher(chatModel: ChatModel): DocumentTransformer {
//        return KeywordMetadataEnricher(chatModel, 4)
//    }
//
//    // DocumentWriter
//    @Bean
//    fun jsonConsoleDocumentWriter(objectMapper: ObjectMapper): DocumentWriter {
//        return DocumentWriter {
//            logger.info("======= save chunks size ${it.size} ========\n")
//
//            try {
//                logger.info(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(it))
//            } catch (e: JsonProcessingException) {
//                throw RuntimeException(e)
//            }
//
//            logger.info("====================================")
//        }
//    }
//
//    @Bean
//    fun vectorStore(embeddingModel: EmbeddingModel): VectorStore {
//        return SimpleVectorStore.builder(embeddingModel).build()
//    }
//
//    @Order(1)
//    @Bean
//    fun initEtlPipeline(
//        documentReaders: List<DocumentReader>,
//        textSplitter: DocumentTransformer,
//        keywordMetadataEnricher: DocumentTransformer,
//        documentWriters: List<DocumentWriter>,
//    ): ApplicationRunner {
//        return ApplicationRunner {
//            documentReaders.map { reader ->
//                reader.read()
//            }.map {
//                textSplitter.apply(it)
//            }.map {
//                keywordMetadataEnricher.apply(it)
//            }.forEach { documents ->
//                documentWriters.forEach { documentWriter ->
//                    documentWriter.write(documents)
//                }
//            }
//        }
//    }
//
//    // Enable RAG
//    @Bean
//    fun retrievalAugmentationAdvisor(
//        vectorStore: VectorStore,
//        documentsPostProcessor: Optional<DocumentPostProcessor>
//    ): RetrievalAugmentationAdvisor {
//        val retrievalAugmentationAdvisorBuilder: RetrievalAugmentationAdvisor.Builder =
//            RetrievalAugmentationAdvisor.builder()
//                .queryAugmenter(ContextualQueryAugmenter.builder().allowEmptyContext(true).build())
//                .documentRetriever(
//                    VectorStoreDocumentRetriever.builder()
//                        .similarityThreshold(0.3)
//                        .topK(3)
//                        .vectorStore(vectorStore)
//                        .build()
//                )
//
//        documentsPostProcessor.ifPresent(retrievalAugmentationAdvisorBuilder::documentPostProcessors)
//        return retrievalAugmentationAdvisorBuilder.build()
//    }
//
//    @ConditionalOnProperty(prefix = "app.cli", name = ["enabled"], havingValue = "true")
//    @Bean
//    fun printDocumentsPostProcessor(): DocumentPostProcessor {
//        return DocumentPostProcessor { _, documents ->
//            logger.info("\n[ Search Results ]")
//            logger.info("===============================================")
//
//            if (documents.isEmpty()) {
//                logger.info("  No search results found.")
//                logger.info("===============================================")
//                return@DocumentPostProcessor documents
//            }
//
//            for (i in 0..<documents.size) {
//                val document: Document = documents[i]
//                logger.info("▶ ${i + 1} Document, Score: ${document.score?.let { "%.2f".format(it)}}}")
//                logger.info("-----------------------------------------------")
//                logger.info(document.text)
//                logger.info("===============================================")
//            }
//            print("\n[ RAG 사용 응답 ]\n\n")
//            documents
//        }
//    }
//}