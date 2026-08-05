package ru.ezhov.learnlanggraph4j

import org.bsc.langgraph4j.GraphDefinition.END
import org.bsc.langgraph4j.GraphDefinition.START
import org.bsc.langgraph4j.StateGraph
import org.bsc.langgraph4j.action.AsyncNodeAction.node_async
import org.bsc.langgraph4j.action.NodeAction
import org.bsc.langgraph4j.state.AgentState
import org.bsc.langgraph4j.state.Channel
import org.bsc.langgraph4j.state.Channels
import java.util.concurrent.atomic.AtomicInteger

// https://langgraph4j.github.io/langgraph4j/main/getting-started/
fun main() {
    val greeterNode = GreeterNode()
    val responderNode = ResponderNode()

    // Define the graph structure
    val stateGraph = StateGraph(SimpleState.SCHEMA) { initData -> SimpleState(initData) }
        .addNode(greeterNode.nodeName, node_async(greeterNode))
        .addNode(responderNode.nodeName, node_async(responderNode))
        // Define edges
        .addEdge(START, greeterNode.nodeName) // Start with the greeter node
        .addEdge(greeterNode.nodeName, responderNode.nodeName)
        .addEdge(responderNode.nodeName, END)   //

    // Compile the graph
    val compileGraph = stateGraph.compile()

    // Run the graph
    // The `stream` method returns an AsyncGenerator.
    // For simplicity, we'll collect results. In a real app, you might process them as they arrive.
    // Here, the final state after execution is the item of interest.
    // Выполняет граф и возвращает AsyncGenerator<S>.
    // Каждый полученный элемент представляет собой состояние S после завершения работы узла.
    // Это полезно для наблюдения за состоянием на каждом шаге или для потоковой передачи частичных результатов.
    val input = HashMap<String, Any>().apply { put(SimpleState.MESSAGES_KEY, "Let's, begin!") }
    for (item in compileGraph.stream(input)) {
        println(item)
    }

    // Проверка того, что можно запускать граф несколько раз и всё это время будет обрабатываться тот же узел.
    for (i in 1..10) {
        // Выполняет граф и возвращает объект CompletableFuture<S>,
        // который завершается с конечным состоянием графа после достижения узла END.
        val invoke = compileGraph.invoke(input).get()
        println(invoke.messages())
    }
}

class SimpleState(initData: MutableMap<String, Any>) : AgentState(initData) {
    companion object {
        const val MESSAGES_KEY = "messages"

        val SCHEMA: MutableMap<String, Channel<*>> =
            mutableMapOf(
                MESSAGES_KEY to Channels.appender { mutableListOf<String>() }
            )
    }


    fun messages(): MutableList<String> {
        return this
            .value<MutableList<String>>(MESSAGES_KEY)
            .orElse(mutableListOf())
    }
}

// Node that adds a greeting
class GreeterNode : NodeAction<SimpleState> {
    private val atomicInteger = AtomicInteger()

    val nodeName = "greeter"

    override fun apply(state: SimpleState): MutableMap<String, Any> {
        println("GreeterNode executing. Current messages: " + state.messages())
        return mutableMapOf(SimpleState.MESSAGES_KEY to "Hello from GreeterNode! ${atomicInteger.getAndIncrement()}")
    }
}

// Node that adds a response
class ResponderNode : NodeAction<SimpleState> {
    private val atomicInteger = AtomicInteger()
    val nodeName = "responder"

    override fun apply(state: SimpleState): MutableMap<String, Any> {
        println("ResponderNode executing. Current messages: " + state.messages())
        val currentMessages = state.messages()
        if (currentMessages.contains("Hello from GreeterNode!")) {
            return mutableMapOf(SimpleState.MESSAGES_KEY to "Acknowledged greeting! ${atomicInteger.getAndIncrement()}")
        }
        return mutableMapOf(SimpleState.MESSAGES_KEY to "No greeting found. ${atomicInteger.getAndIncrement()}")
    }
}