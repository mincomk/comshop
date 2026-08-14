package com.github.ityeri.comshop.impl

import com.github.ityeri.comshop.api.node.ComshopCommandNode
import com.github.ityeri.comshop.api.node.Node
import com.github.ityeri.comshop.impl.converter.toBrigadierFragment
import com.mojang.brigadier.Command
import io.papermc.paper.command.brigadier.CommandSourceStack

data class Tail(
    val children: List<BrigadierNodeBuilder> = emptyList(),
    val command: Command<CommandSourceStack>? = null
)

fun expand(node: Node<ComshopCommandNode>, aft: Tail): Tail =
    when (node) {
        is Node.SingleNode -> comshopCommandNodeToBrigadierNodeBuilder(node.value, aft)

        is Node.ChainNode -> node.nodes.toList().foldRight(aft) { child, acc ->
            expand(child, acc)
        }

        is Node.UnionNode -> node.nodes
            .map { expand(it, aft) }
            .fold(Tail()) { acc, branch ->
                Tail(
                    acc.children + branch.children,
                    mergeCommand(acc.command, branch.command)
                )
            }
    }

fun comshopCommandNodeToBrigadierNodeBuilder(value: ComshopCommandNode, aft: Tail) =
    when (val frag = value.toBrigadierFragment()) {
        is BrigadierFragment.NodeBuilderFragment -> {
            frag.builder.children.addAll(aft.children)
            frag.builder.command = aft.command

            Tail(
                listOf(frag.builder),
                null
            )
        }

        is BrigadierFragment.ExecutionFragment -> Tail(
            aft.children,
            frag.command
        )
    }

private fun mergeCommand(
    a: Command<CommandSourceStack>?,
    b: Command<CommandSourceStack>?
): Command<CommandSourceStack>? =
    when {
        a == null -> b
        b == null -> a
        a === b -> a
        else -> throw IllegalStateException(
            "A union node has more than one executable branch at the same command position. "
                    + "Brigadier can only attach a single command to a node"
        )
    }
