// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/util/AdjacencyGraph.java（1:1，仅重写包名）
package com.hbm.util;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.Stack;

public class AdjacencyGraph<T> {
   private HashMap<T, HashSet<T>> adjacencyMatrix = new HashMap<>();

   public void add(T object, HashSet<T> adjNodes) {
      if (!this.contains(object)) {
         this.adjacencyMatrix.put(object, adjNodes);
         Iterator<T> iterator = adjNodes.iterator();

         while (iterator.hasNext()) {
            this.adjacencyMatrix.get(iterator.next()).add(object);
         }
      }
   }

   public boolean contains(T node) {
      return this.adjacencyMatrix.get(node) != null;
   }

   public boolean isNeighbor(T a, T b) {
      HashSet<T> set = this.adjacencyMatrix.get(a);
      return set != null ? set.contains(b) : false;
   }

   public final Set<T> getKeys() {
      return this.adjacencyMatrix.keySet();
   }

   public HashSet<T> getAllNodesConnectedToNode(T node) {
      HashSet<T> removableNodes = new HashSet<>();
      this.getAllNodesConnectedToBlock(node, removableNodes);
      return removableNodes;
   }

   private void getAllNodesConnectedToBlock(T node, HashSet<T> removableNodes) {
      Stack<T> stack = new Stack<>();
      stack.push(node);
      removableNodes.add(node);

      while (!stack.isEmpty()) {
         T stackElement = stack.pop();

         for (T nextElement : this.adjacencyMatrix.get(stackElement)) {
            if (!removableNodes.contains(nextElement)) {
               stack.push(nextElement);
               removableNodes.add(nextElement);
            }
         }
      }
   }

   private boolean findPathToBlock(T from, T to, HashSet<T> removableNodes) {
      Stack<T> stack = new Stack<>();
      stack.push(from);

      while (!stack.isEmpty()) {
         T stackElement = stack.pop();
         removableNodes.add(stackElement);

         for (T nextElement : this.adjacencyMatrix.get(stackElement)) {
            if (to.equals(nextElement)) {
               return true;
            }

            if (!removableNodes.contains(nextElement)) {
               stack.push(nextElement);
            }
         }
      }

      return false;
   }

   public boolean doesPathExist(T from, T to) {
      HashSet<T> pos = new HashSet<>();
      return this.findPathToBlock(from, to, pos);
   }

   public Collection<T> removeAllNodesConnectedTo(T node) {
      HashSet<T> removableNode = this.getAllNodesConnectedToNode(node);
      Iterator<T> iterator = removableNode.iterator();

      while (iterator.hasNext()) {
         this.adjacencyMatrix.remove(iterator.next());
      }

      return removableNode;
   }

   public void remove(T node) {
      HashSet<T> set = this.adjacencyMatrix.get(node);
      if (set != null) {
         Iterator<T> iterator = set.iterator();

         while (iterator.hasNext()) {
            this.adjacencyMatrix.get(iterator.next()).remove(node);
         }
      }

      this.adjacencyMatrix.remove(node);
   }

   public void clear() {
      this.adjacencyMatrix.clear();
   }

   public int size() {
      return this.adjacencyMatrix.size();
   }
}
