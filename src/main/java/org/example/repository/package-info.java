/**
 * Single-process repositories. Entity identity is shared for the lifetime of the
 * program, as in phase two. Query lists are snapshots of membership. Callers use
 * explicit saves for changed entities. Queries never return null containers.
 * I/O failures must propagate as DataAccessException, never as absent records.
 * This demo does not offer concurrent sessions or cross-repository transactions.
 */
package org.example.repository;
