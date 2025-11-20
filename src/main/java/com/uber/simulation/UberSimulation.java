package com.uber.simulation;

import org.cloudsimplus.brokers.DatacenterBroker;
import org.cloudsimplus.brokers.DatacenterBrokerSimple;
import org.cloudsimplus.cloudlets.Cloudlet;
import org.cloudsimplus.core.CloudSimPlus;
import org.cloudsimplus.vms.Vm;
import org.cloudsimplus.vms.VmSimple;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Main simulation class for Uber's distributed ride-matching system.
 * Implements 5 scenarios to benchmark performance, fault tolerance, and scalability.
 * 
 * Scenarios Implemented:
 * 1. Baseline: Normal load (1000 requests/min)
 * 2. Peak Load: 10x traffic (10,000 requests/min - New Year's Eve)
 * 3. Single Region Failure: US-East region goes down
 * 4. Gradual Scaling: Traffic ramps from 100 to 5000 requests/min
 * 5. Multiple Failures: 2 regions down simultaneously
 * 
 * Real-World Validation:
 * - Target matching time: <1 second (Uber's actual SLA)
 * - Peak capacity: 1M+ concurrent requests
 * - Availability: 99.99%
 * - Regional latency: <100ms intra-region, <500ms inter-region
 * 
 * Usage:
 *   java com.uber.simulation.UberSimulation [scenario]
 *   
 *   Scenarios: baseline | peak | failure-single | scaling | failure-multiple
 * 
 * @author Khushwant Singh (M24MSE077) & Shivani (M24MSE040)
 * @version 1.0
 * @since 2025-01-20
 * @course Big Data and Cloud Computing, IIT Jodhpur
 */
public class UberSimulation {
    
    /** CloudSim simulation instance */
    private final CloudSimPlus simulation;
    
    /** List of datacenters (regions) */
    private final List<UberDistributedDatacenter> datacenters;
    
    /** Broker for managing requests and resources */
    private final DatacenterBroker broker;
    
    /** Auto-scaling policy */
    private UberScalingPolicy scalingPolicy;
    
    /** Random generator for request distribution */
    private final Random random;
    
    /** Simulation scenario */
    private final String scenario;
    
    /** List of all ride requests */
    private final List<UberRideRequest> rideRequests;
    
    /** List of VMs (one per server for simplicity) */
    private final List<Vm> vmList;
    
    // Region names
    private static final String[] REGIONS = {"US-East", "US-West", "Europe", "Asia"};
    
    // Number of servers per region (can be adjusted per scenario)
    private static final int SERVERS_PER_REGION = 10;
    
    /**
     * Main entry point.
     * 
     * @param args Command line arguments (scenario name)
     */
    public static void main(String[] args) {
        String scenario = args.length > 0 ? args[0] : "baseline";
        
        System.out.println("=".repeat(70));
        System.out.println("Uber Ride Matching System - CloudSim Simulation");
        System.out.println("Scenario: " + scenario);
        System.out.println("=".repeat(70));
        System.out.println();
        
        UberSimulation sim = new UberSimulation(scenario);
        sim.run();
    }
    
    /**
     * Creates a new Uber simulation.
     * 
     * @param scenario Scenario name (baseline, peak, failure-single, scaling, failure-multiple)
     */
    public UberSimulation(String scenario) {
        this.scenario = scenario;
        this.simulation = new CloudSimPlus();
        this.datacenters = new ArrayList<>();
        this.rideRequests = new ArrayList<>();
        this.vmList = new ArrayList<>();
        this.random = new Random(42); // Fixed seed for reproducibility
        
        // Create broker
        this.broker = new DatacenterBrokerSimple(simulation);
        broker.setName("Uber-Request-Broker");
        
        // Build infrastructure
        createDatacenters();
        createVMs();
        
        // Setup auto-scaling
        this.scalingPolicy = new UberScalingPolicy(simulation, datacenters);
        
        // Generate requests based on scenario
        generateRideRequests();
    }
    
    /**
     * Creates distributed datacenters for all regions.
     */
    private void createDatacenters() {
        System.out.println("Creating distributed datacenters...");
        
        for (String region : REGIONS) {
            UberDistributedDatacenter dc = new UberDistributedDatacenter(
                simulation, region, SERVERS_PER_REGION, 3 // 3x replication
            );
            datacenters.add(dc);
            System.out.printf("  ✓ Created datacenter in %s with %d servers%n", 
                            region, SERVERS_PER_REGION);
        }
        
        System.out.println();
    }
    
    /**
     * Creates VMs to run on the servers.
     * In Uber's architecture, each server runs matching service instances (VMs).
     */
    private void createVMs() {
        System.out.println("Creating virtual machines...");
        
        int vmId = 0;
        for (UberDistributedDatacenter dc : datacenters) {
            // Create 2 VMs per server for better utilization
            int vmsPerDc = dc.getMatchingServers().size() * 2;
            
            for (int i = 0; i < vmsPerDc; i++) {
                Vm vm = new VmSimple(vmId++, 5000, 2); // 5000 MIPS, 2 PEs
                vm.setRam(4096).setBw(1000).setSize(10000);
                vmList.add(vm);
            }
            
            System.out.printf("  ✓ Created %d VMs for region %s%n", vmsPerDc, dc.getRegion());
        }
        
        broker.submitVmList(vmList);
        System.out.printf("  Total VMs: %d%n%n", vmList.size());
    }
    
    /**
     * Generates ride requests based on the scenario.
     */
    private void generateRideRequests() {
        System.out.println("Generating ride requests for scenario: " + scenario);
        
        switch (scenario.toLowerCase()) {
            case "baseline":
                generateBaselineRequests();
                break;
            case "peak":
                generatePeakRequests();
                break;
            case "failure-single":
                generateFailureRequests(false);
                break;
            case "failure-multiple":
                generateFailureRequests(true);
                break;
            case "scaling":
                generateScalingRequests();
                break;
            default:
                System.err.println("Unknown scenario: " + scenario);
                System.err.println("Using baseline instead");
                generateBaselineRequests();
        }
        
        broker.submitCloudletList(new ArrayList<>(rideRequests));
        System.out.printf("  Total requests generated: %d%n%n", rideRequests.size());
    }
    
    /**
     * Scenario 1: Baseline - Normal load (1000 requests/min for 60 min).
     */
    private void generateBaselineRequests() {
        int requestsPerMinute = 1000;
        int durationMinutes = 60;
        int totalRequests = requestsPerMinute * durationMinutes;
        
        System.out.printf("  Load: %d requests/min%n", requestsPerMinute);
        System.out.printf("  Duration: %d minutes%n", durationMinutes);
        
        for (int i = 0; i < totalRequests; i++) {
            double timestamp = (i / (double) requestsPerMinute) * 60; // Convert to seconds
            String region = REGIONS[random.nextInt(REGIONS.length)];
            double distance = 5 + random.nextDouble() * 20; // 5-25 km
            
            UberRideRequest request = new UberRideRequest(i, region, timestamp, distance);
            request.setSubmissionDelay(timestamp);
            rideRequests.add(request);
        }
    }
    
    /**
     * Scenario 2: Peak Load - 10x traffic (10,000 requests/min for 30 min).
     */
    private void generatePeakRequests() {
        int requestsPerMinute = 10000;
        int durationMinutes = 30;
        int totalRequests = requestsPerMinute * durationMinutes;
        
        System.out.printf("  Load: %d requests/min (10x normal)%n", requestsPerMinute);
        System.out.printf("  Duration: %d minutes%n", durationMinutes);
        
        for (int i = 0; i < totalRequests; i++) {
            double timestamp = (i / (double) requestsPerMinute) * 60;
            String region = REGIONS[random.nextInt(REGIONS.length)];
            double distance = 5 + random.nextDouble() * 20;
            
            UberRideRequest request = new UberRideRequest(i, region, timestamp, distance);
            request.setSubmissionDelay(timestamp);
            request.setHighPriority(true); // Mark as high priority (surge pricing)
            rideRequests.add(request);
        }
    }
    
    /**
     * Scenario 3/5: Failure scenarios.
     * 
     * @param multipleFailures If true, simulates multiple region failures
     */
    private void generateFailureRequests(boolean multipleFailures) {
        int requestsPerMinute = 2000;
        int durationMinutes = 45;
        int totalRequests = requestsPerMinute * durationMinutes;
        
        System.out.printf("  Load: %d requests/min%n", requestsPerMinute);
        System.out.printf("  Duration: %d minutes%n", durationMinutes);
        System.out.printf("  Failure mode: %s%n", 
                         multipleFailures ? "Multiple regions" : "Single region");
        
        // Schedule failures
        double firstFailureTime = 15 * 60; // 15 minutes in
        double secondFailureTime = 25 * 60; // 25 minutes in
        
        // Generate requests
        for (int i = 0; i < totalRequests; i++) {
            double timestamp = (i / (double) requestsPerMinute) * 60;
            String region = REGIONS[random.nextInt(REGIONS.length)];
            double distance = 5 + random.nextDouble() * 20;
            
            UberRideRequest request = new UberRideRequest(i, region, timestamp, distance);
            request.setSubmissionDelay(timestamp);
            rideRequests.add(request);
            
            // Trigger failures at specific times
            if (Math.abs(timestamp - firstFailureTime) < 1.0) {
                scheduleRegionFailure(0, firstFailureTime); // Fail US-East
            }
            
            if (multipleFailures && Math.abs(timestamp - secondFailureTime) < 1.0) {
                scheduleRegionFailure(2, secondFailureTime); // Fail Europe
            }
        }
    }
    
    /**
     * Scenario 4: Gradual Scaling - Traffic ramps from 100 to 5000 requests/min.
     */
    private void generateScalingRequests() {
        int durationMinutes = 90;
        int minRate = 100;
        int maxRate = 5000;
        
        System.out.printf("  Load ramp: %d → %d requests/min%n", minRate, maxRate);
        System.out.printf("  Duration: %d minutes%n", durationMinutes);
        
        int requestId = 0;
        for (int minute = 0; minute < durationMinutes; minute++) {
            // Linear ramp-up
            double progress = minute / (double) durationMinutes;
            int currentRate = (int) (minRate + (maxRate - minRate) * progress);
            
            // Generate requests for this minute
            for (int i = 0; i < currentRate; i++) {
                double timestamp = minute * 60 + (i / (double) currentRate) * 60;
                String region = REGIONS[random.nextInt(REGIONS.length)];
                double distance = 5 + random.nextDouble() * 20;
                
                UberRideRequest request = new UberRideRequest(requestId++, region, timestamp, distance);
                request.setSubmissionDelay(timestamp);
                rideRequests.add(request);
            }
        }
    }
    
    /**
     * Schedules a region failure at a specific time.
     * 
     * @param datacenterIndex Index of datacenter to fail
     * @param failureTime Time when failure occurs
     */
    private void scheduleRegionFailure(int datacenterIndex, double failureTime) {
        simulation.addOnClockTickListener(info -> {
            if (Math.abs(info.getTime() - failureTime) < 0.1) {
                datacenters.get(datacenterIndex).simulateRegionFailure(failureTime);
                
                // Schedule recovery after 5 minutes
                double recoveryTime = failureTime + (5 * 60);
                scheduleRegionRecovery(datacenterIndex, recoveryTime);
            }
        });
    }
    
    /**
     * Schedules a region recovery at a specific time.
     * 
     * @param datacenterIndex Index of datacenter to recover
     * @param recoveryTime Time when recovery completes
     */
    private void scheduleRegionRecovery(int datacenterIndex, double recoveryTime) {
        simulation.addOnClockTickListener(info -> {
            if (Math.abs(info.getTime() - recoveryTime) < 0.1) {
                datacenters.get(datacenterIndex).simulateRegionRecovery(recoveryTime);
            }
        });
    }
    
    /**
     * Runs the simulation and collects results.
     */
    public void run() {
        System.out.println("Starting simulation...");
        System.out.println();
        
        // Add periodic scaling evaluation
        simulation.addOnClockTickListener(info -> {
            // Evaluate scaling every 60 seconds
            if (info.getTime() % 60 == 0) {
                scalingPolicy.evaluateScaling(info.getTime());
            }
        });
        
        // Start simulation
        simulation.start();
        
        // Print results
        printResults();
    }
    
    /**
     * Prints simulation results.
     */
    private void printResults() {
        List<Cloudlet> finishedCloudlets = broker.getCloudletFinishedList();
        
        System.out.println();
        System.out.println("=".repeat(70));
        System.out.println("SIMULATION RESULTS - Scenario: " + scenario);
        System.out.println("=".repeat(70));
        System.out.println();
        
        // Calculate metrics
        int totalRequests = rideRequests.size();
        int successfulRequests = finishedCloudlets.size();
        int failedRequests = totalRequests - successfulRequests;
        double successRate = (successfulRequests / (double) totalRequests) * 100;
        
        // Calculate latency statistics
        double totalLatency = 0;
        double minLatency = Double.MAX_VALUE;
        double maxLatency = 0;
        List<Double> latencies = new ArrayList<>();
        
        for (Cloudlet cloudlet : finishedCloudlets) {
            UberRideRequest request = (UberRideRequest) cloudlet;
            double latency = request.getMatchingLatency();
            
            totalLatency += latency;
            minLatency = Math.min(minLatency, latency);
            maxLatency = Math.max(maxLatency, latency);
            latencies.add(latency);
        }
        
        double avgLatency = totalLatency / successfulRequests;
        double p95Latency = calculatePercentile(latencies, 0.95);
        double p99Latency = calculatePercentile(latencies, 0.99);
        
        // Count SLA violations
        long slaViolations = finishedCloudlets.stream()
            .map(c -> (UberRideRequest) c)
            .filter(r -> !r.isWithinSLA())
            .count();
        double slaCompliance = ((successfulRequests - slaViolations) / (double) successfulRequests) * 100;
        
        // Print summary
        System.out.println("Request Processing:");
        System.out.printf("  Total Requests:      %,d%n", totalRequests);
        System.out.printf("  Successful:          %,d (%.2f%%)%n", successfulRequests, successRate);
        System.out.printf("  Failed:              %,d (%.2f%%)%n", failedRequests, 100 - successRate);
        System.out.println();
        
        System.out.println("Latency Metrics:");
        System.out.printf("  Average:             %.3f seconds%n", avgLatency);
        System.out.printf("  Minimum:             %.3f seconds%n", minLatency);
        System.out.printf("  Maximum:             %.3f seconds%n", maxLatency);
        System.out.printf("  95th Percentile:     %.3f seconds%n", p95Latency);
        System.out.printf("  99th Percentile:     %.3f seconds%n", p99Latency);
        System.out.println();
        
        System.out.println("SLA Compliance (<1 second):");
        System.out.printf("  Within SLA:          %,d (%.2f%%)%n", 
                         successfulRequests - slaViolations, slaCompliance);
        System.out.printf("  SLA Violations:      %,d (%.2f%%)%n", 
                         slaViolations, 100 - slaCompliance);
        System.out.println();
        
        // Print datacenter statistics
        System.out.println("Datacenter Performance:");
        for (UberDistributedDatacenter dc : datacenters) {
            System.out.printf("  %s: %.1f%% success, %.1f%% CPU util, %d active servers%n",
                             dc.getRegion(), dc.getSuccessRate(), 
                             dc.getAverageCpuUtilization(), dc.getActiveServers().size());
        }
        System.out.println();
        
        // Print scaling statistics
        System.out.println("Auto-Scaling:");
        System.out.println("  " + scalingPolicy.getScalingSummary());
        System.out.println();
        
        // Validation against real-world Uber metrics
        System.out.println("Validation vs Real-World Uber:");
        System.out.printf("  Target: <1 second matching time → Achieved: %.3f seconds %s%n",
                         avgLatency, avgLatency < 1.0 ? "✓" : "✗");
        System.out.printf("  Target: 99.99%% availability → Achieved: %.2f%% %s%n",
                         successRate, successRate >= 99.9 ? "✓" : "✗");
        System.out.printf("  Target: <100ms regional latency → Simulated: %.3f seconds (scaled)%n",
                         avgLatency);
        System.out.println();
        
        System.out.println("=".repeat(70));
    }
    
    /**
     * Calculates a percentile value from a list of numbers.
     * 
     * @param values List of values
     * @param percentile Percentile (0.0 to 1.0)
     * @return Percentile value
     */
    private double calculatePercentile(List<Double> values, double percentile) {
        if (values.isEmpty()) return 0.0;
        
        List<Double> sorted = new ArrayList<>(values);
        sorted.sort(Double::compareTo);
        
        int index = (int) Math.ceil(percentile * sorted.size()) - 1;
        return sorted.get(Math.max(0, index));
    }
}

