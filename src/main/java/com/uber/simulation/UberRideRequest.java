package com.uber.simulation;

import org.cloudsimplus.cloudlets.CloudletSimple;

/**
 * Represents a ride request in the Uber system modeled as a CloudSim Cloudlet.
 * Each ride request requires processing time (matching algorithm) to find a suitable driver.
 * 
 * Key Properties:
 * - requestId: Unique identifier for the ride request
 * - origin: Geographic coordinates of pickup location  
 * - destination: Geographic coordinates of dropoff location
 * - timestamp: Time when request was created
 * - priority: Service level (regular, UberX, UberBlack, etc.)
 * - processingTime: Time required for matching algorithm (in MI - Million Instructions)
 * 
 * Real-World Context:
 * Uber processes 15M+ ride requests daily with <1 second matching time.
 * Each request requires:
 * - Driver availability check
 * - Distance/ETA calculation
 * - Price estimation
 * - Matching algorithm execution
 * 
 * @author Khushwant Singh (M24MSE077) & Shivani (M24MSE040)
 * @version 1.0
 * @since 2025-01-20
 * @course Big Data and Cloud Computing, IIT Jodhpur
 */
public class UberRideRequest extends CloudletSimple {
    
    /** Geographic region where request originated (e.g., "US-East", "Europe") */
    private final String region;
    
    /** Service tier: REGULAR, UBER_X, UBER_BLACK, UBER_POOL */
    private final ServiceTier serviceTier;
    
    /** Timestamp when request was created (simulation time) */
    private final double requestTimestamp;
    
    /** Origin coordinates (simplified as string for simulation) */
    private final String origin;
    
    /** Destination coordinates (simplified as string for simulation) */
    private final String destination;
    
    /** Estimated trip distance in kilometers */
    private final double estimatedDistance;
    
    /** Whether this is a high-priority request (surge pricing active) */
    private boolean highPriority;
    
    /**
     * Service tier enumeration matching Uber's real-world offerings.
     */
    public enum ServiceTier {
        UBER_POOL(100),      // Shared rides, lowest priority
        UBER_X(200),         // Standard service
        UBER_COMFORT(300),   // Mid-tier service
        UBER_BLACK(500);     // Premium service, highest priority
        
        private final int processingUnits;
        
        ServiceTier(int processingUnits) {
            this.processingUnits = processingUnits;
        }
        
        public int getProcessingUnits() {
            return processingUnits;
        }
    }
    
    /**
     * Creates a new Uber ride request.
     * 
     * @param id Unique request ID
     * @param length Processing time in MI (Million Instructions) - represents matching algorithm complexity
     * @param pesNumber Number of processing elements (CPUs) required
     * @param region Geographic region (US-East, US-West, Europe, Asia)
     * @param serviceTier Service level requested
     * @param timestamp Time when request was created
     * @param origin Pickup location coordinates
     * @param destination Dropoff location coordinates
     * @param estimatedDistance Trip distance in kilometers
     */
    public UberRideRequest(long id, long length, int pesNumber, String region, 
                           ServiceTier serviceTier, double timestamp,
                           String origin, String destination, double estimatedDistance) {
        super(id, length, pesNumber);
        this.region = region;
        this.serviceTier = serviceTier;
        this.requestTimestamp = timestamp;
        this.origin = origin;
        this.destination = destination;
        this.estimatedDistance = estimatedDistance;
        this.highPriority = false;
        
        // Set file size and output size (representing data transfer)
        // Input: User data, location, preferences = 1 KB
        // Output: Matched driver info, ETA, price = 2 KB
        this.setFileSize(1024);      // 1 KB input
        this.setOutputSize(2048);    // 2 KB output
    }
    
    /**
     * Creates a standard Uber X ride request with default processing requirements.
     * 
     * @param id Unique request ID
     * @param region Geographic region
     * @param timestamp Request creation time
     * @param estimatedDistance Trip distance in kilometers
     */
    public UberRideRequest(long id, String region, double timestamp, double estimatedDistance) {
        this(id, 
             10000,  // Standard processing: 10,000 MI (10 billion instructions)
             1,      // Single CPU core sufficient for most requests
             region, 
             ServiceTier.UBER_X, 
             timestamp,
             "Origin-" + id,
             "Dest-" + id,
             estimatedDistance);
    }
    
    /**
     * Gets the geographic region for this request.
     * @return Region identifier (e.g., "US-East")
     */
    public String getRegion() {
        return region;
    }
    
    /**
     * Gets the service tier for this request.
     * @return ServiceTier enum value
     */
    public ServiceTier getServiceTier() {
        return serviceTier;
    }
    
    /**
     * Gets the timestamp when this request was created.
     * @return Simulation time when request originated
     */
    public double getRequestTimestamp() {
        return requestTimestamp;
    }
    
    /**
     * Gets the origin location.
     * @return Origin coordinates as string
     */
    public String getOrigin() {
        return origin;
    }
    
    /**
     * Gets the destination location.
     * @return Destination coordinates as string
     */
    public String getDestination() {
        return destination;
    }
    
    /**
     * Gets the estimated trip distance.
     * @return Distance in kilometers
     */
    public double getEstimatedDistance() {
        return estimatedDistance;
    }
    
    /**
     * Checks if this is a high-priority request.
     * High priority is set during surge pricing or for premium services.
     * @return true if high priority
     */
    public boolean isHighPriority() {
        return highPriority || serviceTier == ServiceTier.UBER_BLACK;
    }
    
    /**
     * Sets the high-priority flag for this request.
     * Used during surge pricing scenarios.
     * @param highPriority true to mark as high priority
     */
    public void setHighPriority(boolean highPriority) {
        this.highPriority = highPriority;
    }
    
    /**
     * Calculates the matching latency for this request.
     * This is the time from submission to completion.
     * 
     * @return Latency in seconds
     */
    public double getMatchingLatency() {
        if (getFinishTime() > 0) {
            return getFinishTime() - getSubmissionDelay();
        }
        return -1; // Not finished yet
    }
    
    /**
     * Checks if this request was successfully matched within SLA.
     * Uber's SLA: <1 second for 95% of requests
     * 
     * @return true if matched within 1 second
     */
    public boolean isWithinSLA() {
        double latency = getMatchingLatency();
        return latency > 0 && latency < 1.0; // <1 second SLA
    }
    
    @Override
    public String toString() {
        return String.format("UberRideRequest{id=%d, region=%s, tier=%s, distance=%.1fkm, status=%s}",
                getId(), region, serviceTier, estimatedDistance, getStatus());
    }
}

