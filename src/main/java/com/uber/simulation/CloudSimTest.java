package com.uber.simulation;

import org.cloudsimplus.cloudlets.Cloudlet;
import org.cloudsimplus.cloudlets.CloudletSimple;
import org.cloudsimplus.core.CloudSimPlus;
import org.cloudsimplus.datacenters.Datacenter;
import org.cloudsimplus.datacenters.DatacenterSimple;
import org.cloudsimplus.hosts.Host;
import org.cloudsimplus.hosts.HostSimple;
import org.cloudsimplus.resources.Pe;
import org.cloudsimplus.resources.PeSimple;
import org.cloudsimplus.vms.Vm;
import org.cloudsimplus.vms.VmSimple;
import org.cloudsimplus.brokers.DatacenterBroker;
import org.cloudsimplus.brokers.DatacenterBrokerSimple;

import java.util.ArrayList;
import java.util.List;

/**
 * Simple CloudSim Plus test to verify environment setup.
 * This will be replaced with the actual Uber simulation implementation.
 * 
 * @author Khushwant Singh & Shivani
 * @version 1.0
 * @since 2025-01-20
 */
public class CloudSimTest {
    
    private static final int HOSTS = 2;
    private static final int HOST_PES = 8;
    private static final int VMS = 2;
    private static final int VM_PES = 4;
    private static final int CLOUDLETS = 4;
    private static final int CLOUDLET_LENGTH = 10000;

    private final CloudSimPlus simulation;
    private List<Cloudlet> cloudletList;
    private List<Vm> vmList;

    /**
     * Starts the simulation test.
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        new CloudSimTest();
    }

    /**
     * Default constructor that creates and runs a simple simulation.
     */
    private CloudSimTest() {
        System.out.println("============================================");
        System.out.println("CloudSim Plus Environment Test");
        System.out.println("============================================\n");

        simulation = new CloudSimPlus();

        Datacenter datacenter = createDatacenter();
        DatacenterBroker broker = new DatacenterBrokerSimple(simulation);

        vmList = createVms();
        cloudletList = createCloudlets();

        broker.submitVmList(vmList);
        broker.submitCloudletList(cloudletList);

        simulation.start();

        List<Cloudlet> finishedCloudlets = broker.getCloudletFinishedList();
        printResults(finishedCloudlets);

        System.out.println("\n============================================");
        System.out.println("✓ CloudSim Plus setup successful!");
        System.out.println("Ready to implement Uber simulation");
        System.out.println("============================================");
    }

    /**
     * Creates a simple datacenter with 2 hosts.
     * @return the created Datacenter
     */
    private Datacenter createDatacenter() {
        List<Host> hostList = new ArrayList<>(HOSTS);
        for (int i = 0; i < HOSTS; i++) {
            List<Pe> peList = new ArrayList<>(HOST_PES);
            for (int j = 0; j < HOST_PES; j++) {
                peList.add(new PeSimple(1000)); // MIPS
            }

            long ram = 16384; // MB
            long storage = 1000000; // MB
            long bw = 10000; // Mbps

            Host host = new HostSimple(ram, bw, storage, peList);
            hostList.add(host);
        }

        return new DatacenterSimple(simulation, hostList);
    }

    /**
     * Creates a list of VMs.
     * @return the list of created VMs
     */
    private List<Vm> createVms() {
        List<Vm> list = new ArrayList<>(VMS);
        for (int i = 0; i < VMS; i++) {
            Vm vm = new VmSimple(1000, VM_PES); // MIPS, PEs
            vm.setRam(2048).setBw(1000).setSize(10000);
            list.add(vm);
        }
        return list;
    }

    /**
     * Creates a list of Cloudlets (tasks).
     * @return the list of created Cloudlets
     */
    private List<Cloudlet> createCloudlets() {
        List<Cloudlet> list = new ArrayList<>(CLOUDLETS);
        for (int i = 0; i < CLOUDLETS; i++) {
            Cloudlet cloudlet = new CloudletSimple(CLOUDLET_LENGTH, 1);
            cloudlet.setFileSize(300).setOutputSize(300);
            list.add(cloudlet);
        }
        return list;
    }

    /**
     * Prints simulation results.
     * @param list list of finished cloudlets
     */
    private void printResults(List<Cloudlet> list) {
        System.out.println("\nSimulation Results:");
        System.out.println("-------------------");
        System.out.printf("%-10s %-10s %-15s %-15s %-10s%n",
                "Cloudlet", "Status", "Datacenter", "VM", "Time");
        System.out.println("---------------------------------------------------------------");

        for (Cloudlet cloudlet : list) {
            System.out.printf("%-10d %-10s %-15d %-15d %-10.2f%n",
                    cloudlet.getId(),
                    cloudlet.getStatus(),
                    cloudlet.getLastTriedDatacenter().getId(),
                    cloudlet.getVm().getId(),
                    cloudlet.getActualCpuTime());
        }
    }
}

