package com.uber.simulation;

import org.cloudsimplus.core.CloudSimPlus;

import java.util.ArrayList;
import java.util.List;

/**
 * Implements auto-scaling logic for Uber's distributed matching servers.
 * Monitors system load and automatically adds/removes servers to maintain optimal performance.
 * 
 * Real-World Context:
 * Uber uses auto-scaling to handle:
 * - Peak hours (morning/evening commute): 3-5x normal load
 * - Special events (concerts, sports): 10x normal load
 * - New Year's Eve: 15-20x normal load
 * - Gradual demand changes throughout the day
 * 
 * Scaling Strategy:
 * - Scale UP: When avg CPU util > 80% for 2+ minutes
 * - Scale DOWN: When avg CPU util < 20% for 5+ minutes  
 * - Minimum servers: 3 per region (for redundancy)
 * - Maximum servers: 50 per region (cost constraint)
 * - Cool-down period: 5 minutes between scaling actions
 * 
 * Cost Model (Simplified):
 * - Server cost: $0.50 per hour
 * - Bandwidth cost: $0.10 per GB
 * - Storage cost: $0.05 per GB-month
 * - Total cost tracked for ROI analysis
 * 
 * @author Khushwant Singh (M24MSE077) & Shivani (M24MSE040)
 * @version 1.0
 * @since 2025-01-20
 * @course Big Data and Cloud Computing, IIT Jodhpur
 */
public class UberScalingPolicy {
    
    /** CloudSim simulation instance */
    private final CloudSimPlus simulation;
    
    /** List of datacenters to monitor and scale */
    private final List<UberDistributedDatacenter> datacenters;
    
    /** Threshold for scaling up (CPU utilization %) */
    private final double scaleUpThreshold;
    
    /** Threshold for scaling down (CPU utilization %) */
    private final double scaleDownThreshold;
    
    /** Minimum number of servers per datacenter */
    private final int minServers;
    
    /** Maximum number of servers per datacenter */
    private final int maxServers;
    
    /** Cool-down period between scaling actions (seconds) */
    private final double cooldownPeriod;
    
    /** Last time scaling occurred for each datacenter */
    private final List<Double> lastScalingTime;
    
    /** Total number of scale-up actions */
    private int scaleUpCount;
    
    /** Total number of scale-down actions */
    private int scaleDownCount;
    
    /** Total cost incurred (for cost-benefit analysis) */
    private double totalCost;
    
    /** Cost per server per hour */
    private static final double SERVER_COST_PER_HOUR = 0.50;
    
    /**
     * Creates a scaling policy with default thresholds.
     * 
     * @param simulation CloudSim simulation instance
     * @param datacenters List of datacenters to manage
     */
    public UberScalingPolicy(CloudSimPlus simulation, List<UberDistributedDatacenter> datacenters) {
        this(simulation, datacenters, 80.0, 20.0, 3, 50, 300.0); // 5 min cooldown
    }
    
    /**
     * Creates a scaling policy with custom parameters.
     * 
     * @param simulation CloudSim simulation instance
     * @param datacenters List of datacenters to manage
     * @param scaleUpThreshold CPU % threshold to trigger scale-up
     * @param scaleDownThreshold CPU % threshold to trigger scale-down
     * @param minServers Minimum servers per datacenter
     * @param maxServers Maximum servers per datacenter
     * @param cooldownPeriod Seconds between scaling actions
     */
    public UberScalingPolicy(CloudSimPlus simulation, List<UberDistributedDatacenter> datacenters,
                            double scaleUpThreshold, double scaleDownThreshold,
                            int minServers, int maxServers, double cooldownPeriod) {
        this.simulation = simulation;
        this.datacenters = new ArrayList<>(datacenters);
        this.scaleUpThreshold = scaleUpThreshold;
        this.scaleDownThreshold = scaleDownThreshold;
        this.minServers = minServers;
        this.maxServers = maxServers;
        this.cooldownPeriod = cooldownPeriod;
        this.lastScalingTime = new ArrayList<>();
        this.scaleUpCount = 0;
        this.scaleDownCount = 0;
        this.totalCost = 0.0;
        
        // Initialize last scaling time for each datacenter
        for (int i = 0; i < datacenters.size(); i++) {
            lastScalingTime.add(-cooldownPeriod); // Allow immediate scaling
        }
    }
    
    /**
     * Evaluates all datacenters and triggers scaling actions if needed.
     * Should be called periodically during simulation.
     * 
     * @param currentTime Current simulation time
     */
    public void evaluateScaling(double currentTime) {
        for (int i = 0; i < datacenters.size(); i++) {
            UberDistributedDatacenter datacenter = datacenters.get(i);
            
            // Skip if not operational
            if (!datacenter.isOperational()) {
                continue;
            }
            
            // Check cooldown period
            double timeSinceLastScaling = currentTime - lastScalingTime.get(i);
            if (timeSinceLastScaling < cooldownPeriod) {
                continue;
            }
            
            // Get current metrics
            double avgCpuUtil = datacenter.getAverageCpuUtilization();
            int activeServers = datacenter.getActiveServers().size();
            
            // Decide scaling action
            if (avgCpuUtil > scaleUpThreshold && activeServers < maxServers) {
                scaleUp(datacenter, i, currentTime);
            } else if (avgCpuUtil < scaleDownThreshold && activeServers > minServers) {
                scaleDown(datacenter, i, currentTime);
            }
        }
    }
    
    /**
     * Scales up a datacenter by adding servers.
     * 
     * @param datacenter Datacenter to scale
     * @param index Datacenter index
     * @param currentTime Current simulation time
     */
    private void scaleUp(UberDistributedDatacenter datacenter, int index, double currentTime) {
        int currentServers = datacenter.getActiveServers().size();
        
        // Calculate how many servers to add (25% of current capacity, min 1)
        int serversToAdd = Math.max(1, (int) Math.ceil(currentServers * 0.25));
        serversToAdd = Math.min(serversToAdd, maxServers - currentServers);
        
        System.out.printf("[SCALE UP] %.2f: Region %s adding %d servers (CPU: %.1f%%, Current: %d)%n",
                         currentTime, datacenter.getRegion(), serversToAdd,
                         datacenter.getAverageCpuUtilization(), currentServers);
        
        // In a real implementation, we would actually add new hosts here
        // For this simulation, we'll activate backup servers if available
        activateBackupServers(datacenter, serversToAdd, currentTime);
        
        // Update tracking
        scaleUpCount++;
        lastScalingTime.set(index, currentTime);
        
        // Update cost (assume servers run for average of 1 hour)
        totalCost += serversToAdd * SERVER_COST_PER_HOUR;
    }
    
    /**
     * Scales down a datacenter by removing servers.
     * 
     * @param datacenter Datacenter to scale
     * @param index Datacenter index
     * @param currentTime Current simulation time
     */
    private void scaleDown(UberDistributedDatacenter datacenter, int index, double currentTime) {
        int currentServers = datacenter.getActiveServers().size();
        
        // Calculate how many servers to remove (10% of current capacity, min 1)
        int serversToRemove = Math.max(1, (int) Math.ceil(currentServers * 0.10));
        serversToRemove = Math.min(serversToRemove, currentServers - minServers);
        
        System.out.printf("[SCALE DOWN] %.2f: Region %s removing %d servers (CPU: %.1f%%, Current: %d)%n",
                         currentTime, datacenter.getRegion(), serversToRemove,
                         datacenter.getAverageCpuUtilization(), currentServers);
        
        // Deactivate backup servers (keep primary servers running)
        deactivateBackupServers(datacenter, serversToRemove);
        
        // Update tracking
        scaleDownCount++;
        lastScalingTime.set(index, currentTime);
    }
    
    /**
     * Activates backup servers when scaling up.
     * 
     * @param datacenter Datacenter to scale
     * @param count Number of servers to activate
     * @param currentTime Current simulation time
     */
    private void activateBackupServers(UberDistributedDatacenter datacenter, int count, double currentTime) {
        List<UberMatchingServer> servers = datacenter.getMatchingServers();
        int activated = 0;
        
        for (UberMatchingServer server : servers) {
            if (!server.isServerActive() && 
                server.getTier() == UberMatchingServer.ServerTier.BACKUP && 
                !server.isServerFailed()) {
                server.setServerActive(true);
                activated++;
                System.out.printf("  → Activated server %s%n", server.getServerId());
                
                if (activated >= count) break;
            }
        }
        
        if (activated < count) {
            System.out.printf("[WARNING] %.2f: Could only activate %d/%d servers in %s%n",
                             currentTime, activated, count, datacenter.getRegion());
        }
    }
    
    /**
     * Deactivates backup servers when scaling down.
     * 
     * @param datacenter Datacenter to scale
     * @param count Number of servers to deactivate
     */
    private void deactivateBackupServers(UberDistributedDatacenter datacenter, int count) {
        List<UberMatchingServer> servers = datacenter.getMatchingServers();
        int deactivated = 0;
        
        // Deactivate backup servers first (keep primary servers)
        for (UberMatchingServer server : servers) {
            if (server.isServerActive() && server.getTier() == UberMatchingServer.ServerTier.BACKUP) {
                server.setServerActive(false);
                deactivated++;
                System.out.printf("  → Deactivated server %s%n", server.getServerId());
                
                if (deactivated >= count) break;
            }
        }
    }
    
    /**
     * Calculates total cost per 1000 requests.
     * Used for cost-benefit analysis in the case study.
     * 
     * @param totalRequests Total number of requests processed
     * @return Cost per 1000 requests in dollars
     */
    public double getCostPer1000Requests(long totalRequests) {
        if (totalRequests == 0) return 0.0;
        return (totalCost / totalRequests) * 1000;
    }
    
    /**
     * Gets the total number of scale-up actions.
     * @return Scale-up count
     */
    public int getScaleUpCount() {
        return scaleUpCount;
    }
    
    /**
     * Gets the total number of scale-down actions.
     * @return Scale-down count
     */
    public int getScaleDownCount() {
        return scaleDownCount;
    }
    
    /**
     * Gets the total cost incurred.
     * @return Total cost in dollars
     */
    public double getTotalCost() {
        return totalCost;
    }
    
    /**
     * Calculates the elasticity score (how responsive scaling is).
     * Higher score = more responsive to load changes.
     * 
     * @return Elasticity score (0-100)
     */
    public double getElasticityScore() {
        int totalScalingActions = scaleUpCount + scaleDownCount;
        if (totalScalingActions == 0) return 0.0;
        
        // Score based on number of scaling actions and balance between up/down
        double actionScore = Math.min(100, totalScalingActions * 10);
        double balanceScore = 100 - Math.abs(scaleUpCount - scaleDownCount) * 5;
        
        return (actionScore * 0.6) + (balanceScore * 0.4);
    }
    
    /**
     * Gets a summary of scaling activity.
     * @return Formatted summary string
     */
    public String getScalingSummary() {
        return String.format(
            "Scaling Summary: %d scale-ups, %d scale-downs, $%.2f total cost, %.1f elasticity score",
            scaleUpCount, scaleDownCount, totalCost, getElasticityScore()
        );
    }
    
    @Override
    public String toString() {
        return String.format("UberScalingPolicy{upThreshold=%.1f%%, downThreshold=%.1f%%, min=%d, max=%d, scaleUps=%d, scaleDowns=%d}",
                scaleUpThreshold, scaleDownThreshold, minServers, maxServers, scaleUpCount, scaleDownCount);
    }
}

