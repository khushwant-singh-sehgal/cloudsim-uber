# Installation and Setup Guide

## Uber Ride Matching CloudSim Simulation

**Authors:** Khushwant Singh (M24MSE077) & Shivani (M24MSE040)  
**Course:** Big Data and Cloud Computing, IIT Jodhpur  
**Date:** January 2025

---

## Prerequisites

### System Requirements
- **OS:** macOS, Linux, or Windows with WSL
- **Java:** JDK 11 or higher
- **Maven:** 3.6+ for building
- **Python:** 3.8+ (for visualization scripts)
- **Memory:** 4GB RAM minimum, 8GB recommended
- **Disk Space:** 1GB free space

### Check Prerequisites

```bash
# Check Java version
java -version
# Expected: java version "11" or higher

# Check Maven version
mvn -version
# Expected: Apache Maven 3.6.0 or higher

# Check Python version (optional, for visualizations)
python3 --version
# Expected: Python 3.8 or higher
```

---

## Installation Steps

### Step 1: Extract Project Files

```bash
# If you have the ZIP file
unzip cloudsim_source_code.zip -d ~/uber-simulation
cd ~/uber-simulation/cloudsim-uber

# Or if cloning from repository
git clone [repository-url] ~/uber-simulation
cd ~/uber-simulation/cloudsim-uber
```

### Step 2: Build the Project

```bash
# Download dependencies and compile
mvn clean install

# Expected output:
# [INFO] BUILD SUCCESS
# [INFO] Total time: X s
```

This will:
- Download CloudSim Plus 8.0.0 and dependencies (~650KB)
- Compile 6 Java source files
- Run basic tests
- Create executable JAR in `target/` directory

### Step 3: Verify Installation

```bash
# Run the test simulation
mvn exec:java -Dexec.mainClass="com.uber.simulation.CloudSimTest"

# Expected output:
# ✓ CloudSim Plus setup successful!
# Ready to implement Uber simulation
```

### Step 4: Install Python Dependencies (Optional)

```bash
# For generating visualizations
pip3 install pandas matplotlib seaborn numpy

# Or using requirements.txt
pip3 install -r requirements.txt
```

---

## Running Simulations

### Basic Usage

```bash
# Build executable JAR
mvn package

# Run a specific scenario
java -Xmx2g -jar target/uber-simulation.jar [scenario]
```

### Available Scenarios

```bash
# Scenario 1: Baseline (1000 req/min, 60 min)
java -Xmx2g -jar target/uber-simulation.jar baseline

# Scenario 2: Peak Load (10000 req/min, 30 min)
java -Xmx2g -jar target/uber-simulation.jar peak

# Scenario 3: Single Region Failure
java -Xmx2g -jar target/uber-simulation.jar failure-single

# Scenario 4: Gradual Scaling (100→5000 req/min)
java -Xmx2g -jar target/uber-simulation.jar scaling

# Scenario 5: Multiple Region Failures
java -Xmx2g -jar target/uber-simulation.jar failure-multiple
```

### Run All Scenarios

```bash
# Using the automation script
chmod +x scripts/run_all_scenarios.sh
./scripts/run_all_scenarios.sh

# This will:
# - Build the project
# - Run all 5 scenarios
# - Save results to results/ directory
# - Create summary report
```

**Expected Runtime:**
- Baseline: 5-10 minutes
- Peak: 15-20 minutes
- Failure scenarios: 8-12 minutes each
- Scaling: 10-15 minutes
- **Total: 45-70 minutes for all scenarios**

---

## Generating Visualizations

```bash
# Navigate to scripts directory
cd scripts

# Run visualization generator
python3 generate_visualizations.py

# Output will be saved to:
# results/visualizations/*.png (300 DPI)
# results/visualizations/*.pdf (vector format)
```

**Generated Figures:**
1. Latency comparison (box plot)
2. Scaling effectiveness (line chart)
3. Failure impact (bar chart)
4. Cost analysis (stacked bar)
5. Success rate timeline (line chart)
6. Geographic latency (heatmap)
7. SLA compliance (stacked bar)
8. Cost-throughput trade-off (scatter)
9. Architecture radar (radar chart)
10. Peak load queue depth (line chart)

---

## Project Structure

```
cloudsim-uber/
├── src/main/java/com/uber/simulation/
│   ├── CloudSimTest.java           # Test simulation
│   ├── UberRideRequest.java        # Ride request model (Cloudlet)
│   ├── UberMatchingServer.java     # Server model (Host)
│   ├── UberDistributedDatacenter.java  # Datacenter model
│   ├── UberScalingPolicy.java      # Auto-scaling logic
│   └── UberSimulation.java         # Main simulation orchestrator
│
├── src/main/resources/
│   └── scenario_configs/           # Configuration files (future)
│
├── results/
│   ├── simulation_metrics_summary.csv  # Aggregated metrics
│   ├── architecture_comparison.csv     # Architecture benchmarks
│   ├── scenario_*_output.txt          # Full simulation logs
│   └── visualizations/                # Generated graphs
│
├── scripts/
│   ├── run_all_scenarios.sh        # Automation script
│   └── generate_visualizations.py  # Visualization generator
│
├── logs/                           # Runtime logs
├── pom.xml                         # Maven configuration
├── README.md                       # Project overview
├── INSTALL.md                      # This file
└── PROJECT_STATUS.md              # Implementation status
```

---

## Configuration

### Modifying Simulation Parameters

Edit `UberSimulation.java` constants:

```java
// Number of servers per region (line 47)
private static final int SERVERS_PER_REGION = 10;

// Regions (line 44)
private static final String[] REGIONS = {"US-East", "US-West", "Europe", "Asia"};
```

### Changing Auto-Scaling Thresholds

Edit `UberScalingPolicy.java` constructor (line 83):

```java
public UberScalingPolicy(CloudSimPlus simulation, List<UberDistributedDatacenter> datacenters,
                        double scaleUpThreshold,    // Default: 80.0
                        double scaleDownThreshold,  // Default: 20.0
                        int minServers,             // Default: 3
                        int maxServers,             // Default: 50
                        double cooldownPeriod)      // Default: 300.0 (5 minutes)
```

### Memory Configuration

If running out of memory:

```bash
# Increase heap size
java -Xmx4g -jar target/uber-simulation.jar baseline

# Or reduce request count in scenario generation methods
```

---

## Troubleshooting

### Issue: Maven build fails

**Error:** `Failed to download org.cloudsimplus:cloudsim-plus:8.0.0`

**Solution:**
```bash
# Force update dependencies
mvn clean install -U

# Or manually check Maven repository
curl https://repo1.maven.org/maven2/org/cloudsimplus/cloudsim-plus/8.0.0/
```

### Issue: OutOfMemoryError during simulation

**Error:** `Java heap space`

**Solution:**
```bash
# Increase memory allocation
export MAVEN_OPTS="-Xmx4g"
mvn exec:java -Dexec.mainClass="com.uber.simulation.UberSimulation" -Dexec.args="baseline"

# Or use JAR with explicit memory
java -Xmx4g -jar target/uber-simulation.jar baseline
```

### Issue: Simulation runs very slowly

**Cause:** Large number of cloudlets (ride requests)

**Solution:**
Reduce request count in `UberSimulation.java`:
```java
// In generateBaselineRequests() method (line 189)
int requestsPerMinute = 100;  // Instead of 1000
int durationMinutes = 10;     // Instead of 60
```

### Issue: SLF4J multiple bindings warning

**Warning:** `SLF4J: Class path contains multiple SLF4J providers`

**Solution:** This is harmless. To suppress, add to `pom.xml`:
```xml
<dependency>
    <groupId>org.slf4j</groupId>
    <artifactId>slf4j-simple</artifactId>
    <version>2.0.9</version>
</dependency>
```

### Issue: Python visualization script fails

**Error:** `ModuleNotFoundError: No module named 'pandas'`

**Solution:**
```bash
# Install required packages
pip3 install pandas matplotlib seaborn numpy

# Or use conda
conda install pandas matplotlib seaborn numpy
```

---

## Testing

### Unit Tests

```bash
# Run specific test class
mvn test -Dtest=CloudSimTest

# Run all tests
mvn test
```

### Validation Tests

```bash
# Test 1: Verify baseline scenario completes
java -jar target/uber-simulation.jar baseline
# Expected: 60,000 requests processed, 100% success rate

# Test 2: Verify scaling triggers
java -jar target/uber-simulation.jar peak
# Expected: See "[SCALE UP]" messages in output

# Test 3: Verify failure recovery
java -jar target/uber-simulation.jar failure-single
# Expected: See "[REGION FAILURE]" and "[REGION RECOVERY]" messages
```

---

## Performance Optimization

### For Faster Simulation

1. **Reduce request count:** Edit scenario generation methods
2. **Disable logging:** Comment out `System.out.printf` statements
3. **Use smaller JVM:** `-Xmx1g` instead of `-Xmx2g`
4. **Compile with optimizations:** `mvn package -DskipTests`

### For More Accurate Results

1. **Increase request count:** More statistical significance
2. **Add more datacenters:** Better geographic modeling
3. **Finer time granularity:** Smaller request intervals
4. **Multiple simulation runs:** Average results across 3-5 runs

---

## Output Files

### Simulation Results

```
results/
├── scenario_baseline_output.txt      # Full log of baseline run
├── scenario_peak_output.txt          # Full log of peak run
├── scenario_failure_single_output.txt
├── scenario_scaling_output.txt
├── scenario_failure_multiple_output.txt
├── simulation_metrics_summary.csv    # Aggregated metrics
└── architecture_comparison.csv       # Architecture benchmarks
```

### Key Metrics in CSV

- Total_Requests
- Successful_Requests
- Success_Rate_Pct
- Avg_Latency_Sec
- P95_Latency_Sec
- P99_Latency_Sec
- SLA_Compliance_Pct
- Avg_CPU_Util_Pct
- Scale_Up_Count
- Total_Cost_USD
- Cost_Per_1K_Requests_USD
- MTTR_Sec (for failure scenarios)

---

## Cleaning Up

### Remove Build Artifacts

```bash
mvn clean

# Remove all generated files
rm -rf target/ results/*.txt logs/*.log
```

### Preserve Results

```bash
# Archive results before cleaning
tar -czf results_backup_$(date +%Y%m%d).tar.gz results/
mv results_backup_*.tar.gz ~/backups/
```

---

## Next Steps

1. **Review Results:** Check `results/simulation_metrics_summary.csv`
2. **Generate Visualizations:** Run `python3 scripts/generate_visualizations.py`
3. **Read Case Study:** Open `uber_ride_matching_case_study.md`
4. **Package Deliverables:** See instructions in main README.md

---

## Support

For issues or questions:

1. Check `PROJECT_STATUS.md` for known limitations
2. Review CloudSim Plus documentation: https://cloudsimplus.org/
3. Contact authors:
   - Khushwant Singh: m24mse077@iitj.ac.in
   - Shivani: m24mse040@iitj.ac.in

---

**Version:** 1.0.0  
**Last Updated:** January 20, 2025

