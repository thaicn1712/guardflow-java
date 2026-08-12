package io.github.thaicn1712.guardflow;

/**
 * Produces text from an input string — the shape most LLM call wrappers in
 * Java already have (a blocking call, safe to run on a virtual thread). The
 * rest of the ecosystem (cacheflow, traceflow, memoryflow) decorates
 * Handlers the same way a Servlet Filter decorates a request handler: wrap
 * once, get the behavior on every call.
 */
@FunctionalInterface
public interface Handler {
    String run(String input) throws Exception;
}
