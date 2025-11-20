package com.uber.simulation;

import org.cloudsimplus.allocationpolicies.VmAllocationPolicyBestFit;
import org.cloudsimplus.core.CloudSimPlus;
import org.cloudsimplus.datacenters.Datacenter;
import org.cloudsimplus.datacenters.DatacenterSimple;
import org.cloudsimplus.hosts.Host;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Represents a regional datacenter in Uber's distributed architecture.
 * Each datacenter contains multiple matching servers and serves a specific geographic region.
 * 
 * Real-World Architecture:
 * Uber operates multi-region datacenters with:
 * - US-East (Primary for North America)
 * - US-West (Backup and West Coast coverage)
 * - Europe (Frankfurt/Dublin for EU)
 * - Asia-Pacific (Singapore/Tokyo for APAC)
 * 
 * Each region has:
 * - Multiple matching servers (horizontal scaling)
 * - Load balancers for request distribution
 * - Data replication (3x for fault tolerance)
 * - Auto-scaling based on demand
 * 
 * Key Features Implemented:
 * 1. Multi-server deployment per region
 * 2. Failure simulation and recovery
 * 3. Load balancing across healthy servers
 * 4. Geographic request routing
 * 5. Performance metrics collection
 * 
 * @author Khushwant Singh (M24MSE077) & Shivani (M24MSE040)
 * @version 1.0
 * @since 2025-01-20
 * @course Big Data and Cloud Computing, IIT Jodhpur
 */
public class UberDistributedDatacenter extends DatacenterSimple {
    
    /** Geographic region this datacenter serves */
    private final String region;
    
    /** List of matching servers in this datacenter */
    private final List<UberMatchingServer> matchingServers;
    
    /** Replication factor for fault tolerance (typical: 3x) */
    private final int replicationFactor;
    
    /** Whether this datacenter is currently operational */
    private boolean operational;
    
    /** Total requests routed to this datacenter */
    private long totalRequests;
    
    /** Successfully processed requests */
    private long successfulRequests;
    
    /** Failed requests (due to server failures) */
    private long failedRequests;
    
    /** Timestamp of last failure event */
    private double lastFailureTime;
    
    /**
     * Creates a distributed datacenter for a specific region.
     * 
     * @param simulation CloudSim simulation instance
     * @param region Geographic region (US-East, US-West, Europe, Asia)
     * @param numServers Number of matching servers in this datacenter
     * @param replicationFactor Data replication factor (typically 3)
     */
    public UberDistributedDatacenter(CloudSimPlus simulation, String region, 
                                     int numServers, int replicationFactor) {
        super(simulation, createServerList(region, numServers), new VmAllocationPolicyBestFit());
        this.region = region;
        this.replicationFactor = replicationFactor;
        this.matchingServers = new ArrayList<>();
        this.operational = true;
        this.totalRequests = 0;
        this.successfulRequests = 0;
        this.failedRequests = 0;
        this.lastFailureTime = -1;
        
        // Store references to our custom servers
        for (Host host : getHostList()) {
            if (host instanceof UberMatchingServer) {
                matchingServers.add((UberMatchingServer) host);
            }
        }
        
        // Set datacenter name
        setName(String.format("Datacenter-%s", region));
    }
    
    /**
     * Creates the initial set of servers for the datacenter.
     * 
     * @param region Geographic region
     * @param numServers Number of servers to create
     * @return List of Host objects (UberMatchingServers)
     */
    private static List<Host> createServerList(String region, int numServers) {
        List<Host> hostList = new ArrayList<>(numServers);
        
        // Create primary servers (70% of capacity)
        int primaryServers = (int) (numServers * 0.7);
        for (int i = 0; i < primaryServers; i++) {
            hostList.add(new UberMatchingServer(i, region, UberMatchingServer.ServerTier.PRIMARY));
        }
        
        // Create backup servers (30% for failover and scaling)
        for (int i = primaryServers; i < numServers; i++) {
            hostList.add(new UberMatchingServer(i, region, UberMatchingServer.ServerTier.BACKUP));
        }
        
        return hostList;
    }
    
    /**
     * Gets the geographic region.
     * @return Region identifier
     */
    public String getRegion() {
        return region;
    }
    
    /**
     * Gets the replication factor.
     * @return Replication factor (typically 3)
     */
    public int getReplicationFactor() {
        return replicationFactor;
    }
    
    /**
     * Checks if datacenter is operational.
     * @return true if operational
     */
    public boolean isOperational() {
        return operational && hasActiveServers();
    }
    
    /**
     * Checks if datacenter has any active servers.
     * @return true if at least one server is active
     */
    public boolean hasActiveServers() {
        return matchingServers.stream().anyMatch(UberMatchingServer::isServerActive);
    }
    
    /**
     * Gets the list of matching servers.
     * @return List of UberMatchingServer objects
     */
    public List<UberMatchingServer> getMatchingServers() {
        return new ArrayList<>(matchingServers);
    }
    
    /**
     * Gets the list of active (healthy) servers.
     * @return List of active servers
     */
    public List<UberMatchingServer> getActiveServers() {
        return matchingServers.stream()
                .filter(UberMatchingServer::isServerActive)
                .collect(Collectors.toList());
    }
    
    /**
     * Gets the list of failed servers.
     * @return List of failed servers
     */
    public List<UberMatchingServer> getFailedServers() {
        return matchingServers.stream()
                .filter(UberMatchingServer::isServerFailed)
                .collect(Collectors.toList());
    }
    
    /**
     * Simulates a region-wide failure (all servers go down).
     * This simulates scenarios like power outage, network partition, or natural disaster.
     * 
     * @param failureTime Simulation time when failure occurred
     */
    public void simulateRegionFailure(double failureTime) {
        System.out.printf("%n[REGION FAILURE] %.2f: Region %s experiencing complete failure%n", 
                         failureTime, region);
        
        this.operational = false;
        this.lastFailureTime = failureTime;
        
        // Fail all servers in this region
        for (UberMatchingServer server : matchingServers) {
            if (server.isServerActive()) {
                server.simulateFailure(failureTime);
            }
        }
        
        System.out.printf("[REGION FAILURE] %.2f: All %d servers in %s are now offline%n", 
                         failureTime, matchingServers.size(), region);
    }
    
    /**
     * Simulates recovery of the region after failure.
     * 
     * @param recoveryTime Simulation time when recovery completed
     */
    public void simulateRegionRecovery(double recoveryTime) {
        if (operational) {
            System.err.printf("Warning: Attempting to recover region %s that hasn't failed%n", region);
            return;
        }
        
        System.out.printf("%n[REGION RECOVERY] %.2f: Region %s starting recovery...%n", 
                         recoveryTime, region);
        
        this.operational = true;
        
        // Recover all servers
        for (UberMatchingServer server : matchingServers) {
            if (server.isServerFailed()) {
                server.simulateRecovery(recoveryTime);
            }
        }
        
        double mttr = recoveryTime - lastFailureTime;
        System.out.printf("[REGION RECOVERY] %.2f: Region %s fully recovered (MTTR: %.2f seconds)%n", 
                         recoveryTime, region, mttr);
    }
    
    /**
     * Simulates failure of a single server (not entire region).
     * 
     * @param serverIndex Index of server to fail
     * @param failureTime Simulation time when failure occurred
     */
    public void simulateServerFailure(int serverIndex, double failureTime) {
        if (serverIndex < 0 || serverIndex >= matchingServers.size()) {
            System.err.printf("Error: Invalid server index %d in region %s%n", serverIndex, region);
            return;
        }
        
        UberMatchingServer server = matchingServers.get(serverIndex);
        server.simulateFailure(failureTime);
        
        // Check if we still have enough healthy servers
        long activeCount = getActiveServers().size();
        long totalCount = matchingServers.size();
        double healthPercentage = (activeCount / (double) totalCount) * 100;
        
        System.out.printf("[SERVER FAILURE] %.2f: Region %s now has %d/%d active servers (%.1f%% healthy)%n",
                         failureTime, region, activeCount, totalCount, healthPercentage);
        
        // Alert if critical threshold reached (<50% healthy)
        if (healthPercentage < 50) {
            System.out.printf("[WARNING] %.2f: Region %s is below 50%% capacity! Risk of cascade failure!%n",
                             failureTime, region);
        }
    }
    
    /**
     * Records a request being routed to this datacenter.
     * @param success true if request was successfully processed
     */
    public void recordRequest(boolean success) {
        totalRequests++;
        if (success) {
            successfulRequests++;
        } else {
            failedRequests++;
        }
    }
    
    /**
     * Calculates the success rate for this datacenter.
     * @return Success rate as percentage (0-100)
     */
    public double getSuccessRate() {
        if (totalRequests == 0) return 100.0;
        return (successfulRequests / (double) totalRequests) * 100.0;
    }
    
    /**
     * Calculates average CPU utilization across all active servers.
     * @return Average utilization percentage (0-100)
     */
    public double getAverageCpuUtilization() {
        List<UberMatchingServer> activeServers = getActiveServers();
        if (activeServers.isEmpty()) return 0.0;
        
        return activeServers.stream()
                .mapToDouble(UberMatchingServer::getCpuUtilization)
                .average()
                .orElse(0.0);
    }
    
    /**
     * Checks if this datacenter needs to scale up (add more servers).
     * Scaling trigger: >80% average CPU utilization
     * 
     * @return true if should scale up
     */
    public boolean shouldScaleUp() {
        return getAverageCpuUtilization() > 80.0;
    }
    
    /**
     * Checks if this datacenter can scale down (remove servers).
     * Scaling trigger: <20% average CPU utilization and >3 active servers
     * 
     * @return true if can scale down
     */
    public boolean shouldScaleDown() {
        return getAverageCpuUtilization() < 20.0 && getActiveServers().size() > 3;
    }
    
    /**
     * Gets availability percentage for this datacenter.
     * Based on uptime vs total time.
     * 
     * @param totalSimulationTime Total simulation duration
     * @return Availability percentage (0-100)
     */
    public double getAvailability(double totalSimulationTime) {
        if (lastFailureTime < 0) {
            return 100.0; // Never failed
        }
        
        // Calculate total downtime
        double downtime = 0;
        // In a real implementation, we'd track all failure/recovery periods
        // For now, simplified calculation
        
        return ((totalSimulationTime - downtime) / totalSimulationTime) * 100.0;
    }
    
    /**
     * Gets performance summary for this datacenter.
     * @return Formatted summary string
     */
    public String getPerformanceSummary() {
        return String.format(
            "Datacenter %s: %d servers (%d active), %.1f%% CPU util, %.1f%% success rate, %d requests processed",
            region, matchingServers.size(), getActiveServers().size(), 
            getAverageCpuUtilization(), getSuccessRate(), totalRequests
        );
    }
    
    @Override
    public String toString() {
        return String.format("UberDistributedDatacenter{region=%s, servers=%d, active=%d, operational=%b}",
                region, matchingServers.size(), getActiveServers().size(), operational);
    }
}

