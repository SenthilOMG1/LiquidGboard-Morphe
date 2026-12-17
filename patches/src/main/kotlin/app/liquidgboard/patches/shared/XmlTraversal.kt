package app.liquidgboard.patches.shared

import app.morphe.patcher.xml.XmlElement

/** Every element below [this], depth first. */
internal fun XmlElement.descendants(): Sequence<XmlElement> =
    children.asSequence().flatMap { sequenceOf(it) + it.descendants() }
