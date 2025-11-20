#!/bin/bash

##
# Script to run all Uber simulation scenarios and collect results
# 
# Author: Khushwant Singh & Shivani
# Course: Big Data and Cloud Computing, IIT Jodhpur
# Date: January 2025
##

# Colors for output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Get script directory
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

echo "============================================"
echo "Uber Ride Matching CloudSim Experiments"
echo "============================================"
echo ""

# Change to project directory
cd "$PROJECT_DIR" || exit 1

# Build the project first
echo -e "${BLUE}Building project...${NC}"
mvn clean package -q
if [ $? -ne 0 ]; then
    echo -e "${RED}Build failed!${NC}"
    exit 1
fi
echo -e "${GREEN}✓ Build successful${NC}"
echo ""

# Create results directory
mkdir -p results
mkdir -p results/summary

# Array of scenarios
scenarios=("baseline" "peak" "failure-single" "scaling" "failure-multiple")

# Run each scenario
for scenario in "${scenarios[@]}"; do
    echo -e "${BLUE}Running Scenario: $scenario${NC}"
    echo "-------------------------------------------"
    
    # Run simulation and save output
    java -Xmx2g -cp target/uber-simulation.jar \
        com.uber.simulation.UberSimulation "$scenario" \
        > "results/scenario_${scenario}_output.txt" 2>&1
    
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✓ $scenario completed${NC}"
    else
        echo -e "${RED}✗ $scenario failed${NC}"
    fi
    echo ""
done

echo "============================================"
echo -e "${GREEN}All experiments completed!${NC}"
echo "============================================"
echo ""
echo "Results saved to: $PROJECT_DIR/results/"
echo ""
echo "Output files:"
ls -lh results/*.txt | awk '{print "  " $9 " (" $5 ")"}'
echo ""

# Create a summary report
echo "Creating summary report..."
cat > results/summary/experiments_summary.txt << EOF
Uber Ride Matching CloudSim Simulation - Experiment Summary
===========================================================
Date: $(date)
Project: Big Data and Cloud Computing Case Study
Authors: Khushwant Singh (M24MSE077) & Shivani (M24MSE040)

Scenarios Executed:
-------------------
1. Baseline: Normal load (1000 requests/min for 60 min)
2. Peak: 10x traffic (10,000 requests/min for 30 min)
3. Failure-Single: Single region failure scenario
4. Scaling: Gradual traffic ramp (100 to 5000 requests/min)
5. Failure-Multiple: Multiple region failures

Output Files:
-------------
EOF

for scenario in "${scenarios[@]}"; do
    echo "- scenario_${scenario}_output.txt" >> results/summary/experiments_summary.txt
done

echo ""
echo -e "${GREEN}Summary report created: results/summary/experiments_summary.txt${NC}"
echo ""
echo "Next steps:"
echo "1. Review results in results/ directory"
echo "2. Generate visualizations from data"
echo "3. Write case study sections with evidence"
echo ""

