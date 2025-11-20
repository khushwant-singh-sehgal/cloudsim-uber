# Uber Ride Matching System - CloudSim Simulation

## Overview
Implementation of Uber's distributed ride-matching architecture in CloudSim Plus to benchmark performance, fault tolerance, and cost efficiency against alternative architectures.

**Course:** Big Data and Cloud Computing  
**Authors:** Khushwant Singh (M24MSE077) & Shivani (M24MSE040)  
**Institution:** IIT Jodhpur  
**Date:** January 2025

## Project Structure

```
cloudsim-uber/
├── src/main/java/com/uber/simulation/
│   ├── CloudSimTest.java           (Test simulation)
│   ├── UberRideRequest.java        (Cloudlet representing ride requests)
│   ├── UberMatchingServer.java     (Host/VM for matching servers)
│   ├── UberDistributedDatacenter.java  (Datacenter with multi-region)
│   ├── UberScalingPolicy.java      (Auto-scaling logic)
│   ├── UberSimulation.java         (Main simulation runner)
│   └── util/                       (Helper classes)
├── src/main/resources/
│   └── scenario_configs/           (JSON configuration files)
├── results/                        (Simulation output CSV files)
├── logs/                           (Simulation logs)
├── scripts/                        (Shell scripts for running scenarios)
└── pom.xml                         (Maven dependencies)
```

## Requirements
- **Java:** JDK 11 or higher
- **Build Tool:** Apache Maven 3.6+
- **CloudSim Plus:** 8.0.0 (automatically downloaded by Maven)
- **Memory:** 4GB RAM minimum, 8GB recommended
- **Disk Space:** 500MB for project + dependencies

## Setup Instructions

### 1. Verify Java Installation
```bash
java -version
# Should show Java 11 or higher
```

### 2. Verify Maven Installation
```bash
mvn -version
# Should show Maven 3.6 or higher
```

### 3. Download Dependencies
```bash
cd /Users/khsingh/big-data/cloudsim-uber
mvn clean install
```

### 4. Test CloudSim Setup
```bash
mvn exec:java -Dexec.mainClass="com.uber.simulation.CloudSimTest"
```

Expected output: "✓ CloudSim Plus setup successful!"

## Running Simulations

### Test Simulation (Verify Setup)
```bash
java -cp target/uber-simulation.jar com.uber.simulation.CloudSimTest
```

### Main Uber Simulation (Once implemented)
```bash
# Scenario 1: Baseline (normal load)
java -jar target/uber-simulation.jar --scenario baseline

# Scenario 2: Peak Load (10x traffic)
java -jar target/uber-simulation.jar --scenario peak

# Scenario 3: Single Region Failure
java -jar target/uber-simulation.jar --scenario failure-single

# Scenario 4: Gradual Scaling
java -jar target/uber-simulation.jar --scenario scaling

# Scenario 5: Multiple Region Failures
java -jar target/uber-simulation.jar --scenario failure-multiple

# Run all scenarios
./scripts/run_all_scenarios.sh
```

## Simulation Scenarios

### 1. Baseline (Normal Load)
- **Load:** 1,000 ride requests/minute
- **Duration:** 60 minutes simulation time
- **Regions:** All 4 regions active (US-East, US-West, Europe, Asia)
- **Purpose:** Establish performance baseline

### 2. Peak Load (New Year's Eve)
- **Load:** 10,000 ride requests/minute (10x normal)
- **Duration:** 30 minutes simulation time
- **Purpose:** Test auto-scaling effectiveness

### 3. Single Region Failure
- **Load:** 1,000 requests/minute
- **Failure:** US-East region goes down at t=15 min
- **Purpose:** Measure failover recovery time

### 4. Gradual Scaling
- **Load:** Ramps from 100 to 5,000 requests/minute
- **Duration:** 90 minutes simulation time
- **Purpose:** Analyze scaling behavior

### 5. Multiple Region Failures
- **Load:** 2,000 requests/minute
- **Failures:** US-East fails at t=10, Europe fails at t=25
- **Purpose:** Test disaster recovery capabilities

## Output Files

After running simulations, results are saved to:

```
results/
├── scenario_1_baseline.csv         (Raw metrics)
├── scenario_2_peak.csv
├── scenario_3_failure_single.csv
├── scenario_4_scaling.csv
├── scenario_5_failure_multiple.csv
└── summary/
    ├── comparison_table.csv        (Aggregated comparison)
    └── statistical_analysis.csv    (Mean, median, p95, etc.)
```

## Metrics Collected

Each simulation collects the following metrics:
- **Average Matching Time** (seconds)
- **95th Percentile Latency** (seconds)
- **Success Rate** (%)
- **Resource Utilization** (CPU %)
- **Cost per 1000 Matches** (estimated $)
- **Failure Recovery Time** (seconds, for failure scenarios)

## Validation Against Real-World Uber

Our simulation targets these Uber metrics:
- **Matching Time:** <1 second (target: 0.8-1.2s in simulation)
- **Peak Capacity:** 1M+ concurrent requests
- **Availability:** 99.99%
- **Regional Latency:** <100ms (intra-region), <500ms (inter-region)

## Architecture Comparison

The simulation benchmarks three architectures:

1. **Distributed (Uber's Current)**
   - Multi-region datacenters
   - Auto-scaling enabled
   - Fault-tolerant with replication

2. **Centralized**
   - Single datacenter
   - Vertical scaling only
   - No geographic distribution

3. **Batch Processing**
   - Queues requests for 5-minute intervals
   - No real-time matching
   - Lower infrastructure cost

## Development Status

- [x] Maven project setup
- [x] CloudSim Plus integration
- [x] Test simulation working
- [ ] Core classes implementation
- [ ] Scenario implementations
- [ ] Results collection
- [ ] Data visualization
- [ ] Case study writing

## Troubleshooting

### Maven dependency download fails
```bash
mvn clean install -U
# Force update dependencies
```

### OutOfMemoryError during simulation
```bash
export MAVEN_OPTS="-Xmx4g"
# Increase heap size to 4GB
```

### Simulation takes too long
Reduce cloudlet count in configuration files (scenario_configs/*.json)

## Citation

If you use this code, please cite:

```
Singh, K., & Shivani. (2025). Benchmarking Uber's Distributed Ride Matching 
System Using CloudSim Plus. Big Data and Cloud Computing Course Project, 
IIT Jodhpur.
```

## License

This project is for academic purposes as part of the Big Data and Cloud Computing course at IIT Jodhpur.

## Contact

- Khushwant Singh: m24mse077@iitj.ac.in
- Shivani: m24mse040@iitj.ac.in

---

**Last Updated:** November 20, 2025  
**Version:** 1.0.0 (Initial Setup)

