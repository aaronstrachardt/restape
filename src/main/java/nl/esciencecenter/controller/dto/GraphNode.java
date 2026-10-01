package nl.esciencecenter.controller.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class GraphNode {
    private final String id;
    private final String label;
    private final NodeType type;
    /**
     * EDAM format URI declared on a workflow input/output port ({@code null} for tool
     * nodes and for ports without a {@code format}). Lets the frontend map an I/O node
     * to its APE input/output tuple, e.g. to substitute the format.
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private final String format;

    public GraphNode(String id, String label, NodeType type) {
        this(id, label, type, null);
    }

    /**
     * Kind of node in the workflow graph. Constants are lowercase so Jackson
     * serialises them as {@code "input"}/{@code "tool"}/{@code "output"} for the
     * frontend (matching the existing {@code ImageFormat} enum convention).
     */
    public enum NodeType {
        input, tool, output
    }
}
