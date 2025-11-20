package com.uber.simulation;

import org.cloudsimplus.hosts.HostSimple;
import org.cloudsimplus.resources.Pe;
import org.cloudsimplus.resources.PeSimple;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a matching server in Uber's distributed system, modeled as a CloudSim Host.
 * Each server processes ride requests (matching algorithm) for a specific geographic region.
 * 
 * Real-World Context:
 * Uber operates distributed matching servers across multiple regions (US-East, US-West, Europe, Asia).
 * Each server cluster can process thousands of concurrent ride matching requests with sub-second latency.
 * 
 * Technical Specifications (Estimated from Uber's scale):
 * - Processing Power: 10,000+ MIPS per core
 * - CPU Cores: 16-32 per server
 * - RAM: 64-128 GB
 * - Network: 10 Gbps bandwidth
 * - Storage: 1 TB SSD for caching
 * 
 * Architecture:
 * - Each region has multiple servers for horizontal scalability
 * - Servers auto-scale based on request volume
 * - Failed servers trigger automatic failover to healthy servers
 * 
 * @author Khushwant Singh (M24MSE077) & Shivani (M24MSE040)
 * @version 1.0
 * @since 2025-01-20
 * @course Big Data and Cloud Computing, IIT Jodhpur
 */
public class UberMatchingServer extends HostSimple {
    
    /** Geographic region this server serves */
    private final String region;
    
    /** Server ID within the region (e.g., "US-East-Server-1") */
    private final String serverId;
    
    /** Whether this server can currently accept new requests */
    private boolean active;
    
    /** Whether this server has experienced a failure */
    private boolean failed;
    
    /** Timestamp of last failure (for recovery time calculation) */
    private double failureTime;
    
    /** Timestamp of recovery (for MTTR calculation) */
    private double recoveryTime;
    
    /** Number of requests processed by this server */
    private long requestsProcessed;
    
    /** Server tier: PRIMARY (handles normal load) or BACKUP (for failover) */
    private final ServerTier tier;
    
    /**
     * Server tier enumeration.
     */
    public enum ServerTier {
        PRIMARY,    // Normal operation servers
        BACKUP,     // Standby servers for failover
        EDGE        // Edge servers for low-latency local processing
    }
    
    /**
     * Default configuration for a standard Uber matching server.
     * Based on typical cloud VM specifications for high-throughput workloads.
     */
    public static final int DEFAULT_MIPS = 10000;      // Million Instructions Per Second per core
    public static final int DEFAULT_CORES = 16;        // CPU cores
    public static final long DEFAULT_RAM = 65536;      // 64 GB in MB
    public static final long DEFAULT_STORAGE = 1000000; // 1 TB in MB
    public static final long DEFAULT_BANDWIDTH = 10000; // 10 Gbps in Mbps
    
    /**
     * Creates an Uber matching server with default specifications.
     * 
     * @param id Unique host ID
     * @param region Geographic region (US-East, US-West, Europe, Asia)
     * @param tier Server tier (PRIMARY or BACKUP)
     */
    public UberMatchingServer(long id, String region, ServerTier tier) {
        this(id, region, tier, DEFAULT_CORES, DEFAULT_MIPS, DEFAULT_RAM, 
             DEFAULT_BANDWIDTH, DEFAULT_STORAGE);
    }
    
    /**
     * Creates an Uber matching server with custom specifications.
     * 
     * @param id Unique host ID
     * @param region Geographic region
     * @param tier Server tier
     * @param cores Number of CPU cores
     * @param mips Processing power per core (MIPS)
     * @param ram RAM in MB
     * @param bandwidth Network bandwidth in Mbps
     * @param storage Storage in MB
     */
    public UberMatchingServer(long id, String region, ServerTier tier, 
                             int cores, int mips, long ram, long bandwidth, long storage) {
        super(ram, bandwidth, storage, createPeList(cores, mips));
        this.region = region;
        this.serverId = String.format("%s-Server-%d", region, id);
        this.tier = tier;
        this.active = true;
        this.failed = false;
        this.failureTime = -1;
        this.recoveryTime = -1;
        this.requestsProcessed = 0;
        
        // Set power model (servers consume power even when idle)
        // this.setPowerModel(new PowerModelLinear(200, 400)); // 200W idle, 400W peak
    }
    
    /**
     * Creates processing elements (CPU cores) for the server.
     * 
     * @param cores Number of cores
     * @param mips MIPS per core
     * @return List of Pe objects
     */
    private static List<Pe> createPeList(int cores, int mips) {
        List<Pe> peList = new ArrayList<>(cores);
        for (int i = 0; i < cores; i++) {
            peList.add(new PeSimple(mips));
        }
        return peList;
    }
    
    /**
     * Gets the region this server serves.
     * @return Region identifier
     */
    public String getRegion() {
        return region;
    }
    
    /**
     * Gets the server ID.
     * @return Server identifier (e.g., "US-East-Server-1")
     */
    public String getServerId() {
        return serverId;
    }
    
    /**
     * Gets the server tier.
     * @return ServerTier enum value
     */
    public ServerTier getTier() {
        return tier;
    }
    
    /**
     * Checks if the server is active and can accept requests.
     * @return true if active
     */
    public boolean isServerActive() {
        return active && !failed && super.isActive();
    }
    
    /**
     * Sets the server active status.
     * @param active true to activate, false to deactivate
     */
    public void setServerActive(boolean active) {
        this.active = active;
        super.setActive(active);
    }
    
    /**
     * Checks if the server has failed.
     * @return true if failed
     */
    public boolean isServerFailed() {
        return failed;
    }
    
    /**
     * Simulates a server failure.
     * In a distributed system, servers can fail due to hardware issues, network problems, etc.
     * 
     * @param failureTime Simulation time when failure occurred
     */
    public void simulateFailure(double failureTime) {
        this.failed = true;
        this.failureTime = failureTime;
        this.setServerActive(false);
        System.out.printf("[FAILURE] %.2f: Server %s has failed in region %s%n", 
                         failureTime, serverId, region);
    }
    
    /**
     * Simulates server recovery after failure.
     * 
     * @param recoveryTime Simulation time when recovery completed
     */
    public void simulateRecovery(double recoveryTime) {
        if (!failed) {
            System.err.printf("Warning: Attempting to recover server %s that hasn't failed%n", serverId);
            return;
        }
        
        this.failed = false;
        this.recoveryTime = recoveryTime;
        this.setServerActive(true);
        
        double mttr = recoveryTime - failureTime;
        System.out.printf("[RECOVERY] %.2f: Server %s recovered in region %s (MTTR: %.2f seconds)%n", 
                         recoveryTime, serverId, region, mttr);
    }
    
    /**
     * Gets the Mean Time To Recover (MTTR) for this server's last failure.
     * 
     * @return MTTR in seconds, or -1 if no recovery yet
     */
    public double getMTTR() {
        if (failureTime > 0 && recoveryTime > 0) {
            return recoveryTime - failureTime;
        }
        return -1;
    }
    
    /**
     * Increments the count of requests processed by this server.
     */
    public void incrementRequestsProcessed() {
        requestsProcessed++;
    }
    
    /**
     * Gets the total number of requests processed.
     * @return Request count
     */
    public long getRequestsProcessed() {
        return requestsProcessed;
    }
    
    /**
     * Calculates current CPU utilization percentage.
     * 
     * @return Utilization as percentage (0-100)
     */
    public double getCpuUtilization() {
        return (1 - getCpuPercentUtilization() / 100.0) * 100;
    }
    
    /**
     * Checks if server is overloaded (>80% CPU utilization).
     * Used by auto-scaling logic to determine when to add more servers.
     * 
     * @return true if overloaded
     */
    public boolean isOverloaded() {
        return getCpuUtilization() > 80.0;
    }
    
    /**
     * Checks if server is underutilized (<20% CPU utilization).
     * Used by auto-scaling logic to determine when to remove servers.
     * 
     * @return true if underutilized
     */
    public boolean isUnderutilized() {
        return getCpuUtilization() < 20.0 && tier != ServerTier.PRIMARY;
    }
    
    /**
     * Gets a performance score for this server (used for load balancing).
     * Higher score = better performance.
     * 
     * @return Performance score (0-100)
     */
    public double getPerformanceScore() {
        if (!isServerActive() || failed) {
            return 0;
        }
        
        // Score based on available capacity
        double cpuScore = (100 - getCpuUtilization());
        double ramScore = (getRam().getAvailableResource() / (double) getRam().getCapacity()) * 100;
        
        // Weighted average (CPU is more important for matching workload)
        return (cpuScore * 0.7) + (ramScore * 0.3);
    }
    
    @Override
    public String toString() {
        return String.format("UberMatchingServer{id=%s, region=%s, tier=%s, active=%b, failed=%b, cpu=%.1f%%, requests=%d}",
                serverId, region, tier, active, failed, getCpuUtilization(), requestsProcessed);
    }
}

