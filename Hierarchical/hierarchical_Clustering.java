import java.io.*;
import java.util.*;

class Data{
    int index;
    List<Double> data;

    Data(int index,List<Double> data){
        this.index = index;
        this.data = new ArrayList<>(data);
    }
}

class Pair{
    int index;
    List<Double> value;

    Pair(int index,List<Double> value){
        this.index = index;
        this.value = new ArrayList<>(value);
    }
}

public class hierarchical_Clustering {
    List<Data> data = new ArrayList<>();

    List<List<Integer>> clusters = new ArrayList<>();
    String linkageType = "single";
    double distMat[][];
    double[][] origDistMat;
    // List<Integer> dist = new ArrayList<>();
    Scanner sc = new Scanner(System.in);
    String csvName;
    int width = 22;
    boolean isStop = false;
    int noColumns = 0;
     List<Integer> selectedColumnNumbers;

    public void csvReader(){
        System.out.println("\n .................. Hierarchical Clustering Algorithm .................. \n");
        // System.out.print("\n Enter CSV file name : ");
        
        // csvName = sc.nextLine();
        csvName = "Mall_Customers.csv";

        
        try(BufferedReader br = new BufferedReader(new FileReader(csvName))){
            String headerLine = br.readLine();

            String headers[] = headerLine.split(",");
            System.out.println("\nAvailable columns : ");

           
            for(int i=0;i<headers.length;i++){
                System.out.println(i+1 + ". " + headers[i]);
            }

             System.out.print("\nNumber of columns to be selected : ");
             noColumns = sc.nextInt();

            selectedColumnNumbers = new ArrayList<>();

            for(int i=0;i<noColumns;i++){
                 System.out.print("\nEnter " + (i+1)  + " column number : ");
                   int selectedColumnNumber = sc.nextInt();

                   selectedColumnNumbers.add(selectedColumnNumber);
            }
           
            // if(selectedColumnNumber > headers.length())

           String line;
               
           List<List<Double>> tmp = new ArrayList<>();
            for(int i=0;i<noColumns;i++) tmp.add(new ArrayList<>());

            while((line = br.readLine())!=null){
                    String values[] = line.split(",");
                    
                

                    int index = 0;
                    for(int cI : selectedColumnNumbers){
                        int columnIndex = cI-1;
                       double val = Double.parseDouble(values[columnIndex]);
                        tmp.get(index).add(val);
                        index++;
                    }
            }

            
            //  data.add(new Data(index, new ArrayList<>(tmp)));
           

            // System.out.println(tmp);
            int index = 0; 
            for(List<Double> list : tmp){
                data.add(new Data(index,list));
                index++;
            }

            System.out.println("\n\nSelected Data : ");
            for(Data d : data){
                System.out.println(d.index + "  " + d.data);
            }

            int n = data.get(0).data.size();
            distMat = new double[n][n];

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    void getLinkageType(){
        System.out.println("\nSelect linkage type:");

        System.out.println("1. Single linkage");
        System.out.println("2. Complete linkage");
        System.out.println("3. Average linkage");

        System.out.print("\n\nEnter choice : ");

        int choice = sc.nextInt();

        if(choice == 1) linkageType = "single";
        else if(choice == 2) linkageType = "complete";
        else if(choice == 3) linkageType = "average";
        else linkageType = "single";
    }

    List<Double> getRow(int rowIndex){
        List<Double> row = new ArrayList<>();
        for(Data colData : data){
            row.add(colData.data.get(rowIndex));
        }

        return row;
    }

    public void initClusters(){

        for (int i = 0; i < data.get(0).data.size(); i++) {
            List<Integer> cluster = new ArrayList<>();
            cluster.add(i);
            clusters.add(cluster);
        }

         System.out.println("\nInitialized clusters");
        for (int i = 0; i < clusters.size(); i++) {
            System.out.println("Cluster " + i + " : " + clusters.get(i));
        }

    }

   public void calcDistMat() {
    int n = data.get(0).data.size();
    distMat = new double[n][n];
    origDistMat = new double[n][n]; 

    for (int i = 0; i < n; i++) {
        List<Double> pointI = getRow(i);
        for (int j = 0; j < n; j++) {
            if (i == j) {
                distMat[i][j] = 0;
            } else {
                List<Double> pointJ = getRow(j);
                double d = ecludianDist(pointI, pointJ);
                distMat[i][j] = d;
                origDistMat[i][j] = d; 
            }
        }
    }
}


     public void printDistMat(double[][] distMat) {
    int n = clusters.size();
   
    int colWidth = width++; 

    System.out.println("\nDistance Matrix :");

  
    System.out.print(String.format("%-" + colWidth + "s", ""));
    for (int i = 0; i < n; i++) {
        if (!clusters.get(i).isEmpty()) {
            System.out.print(String.format("%-" + colWidth + "s", "C" + clusters.get(i)));
        }
    }
    System.out.println();

    
    for (int i = 0; i < n; i++) {
        if (clusters.get(i).isEmpty()) continue;

        System.out.print(String.format("%-" + colWidth + "s", "C" + clusters.get(i)));

        for (int j = 0; j < n; j++) {
            if (clusters.get(j).isEmpty()) continue;

            double val = distMat[i][j];
            String cell = String.format("%.2f", val);
            System.out.print(String.format("%-" + colWidth + "s", cell));
        }
        System.out.println();
        System.out.println();
        System.out.println();

    }
}



    
   

    public double  ecludianDist(List<Double> a,List<Double> b){
        double sum = 0;

        for(int i=0;i<a.size();i++){
            sum += Math.pow(a.get(i)-b.get(i),2);
        }

        return Math.sqrt(sum);
    }


   int[] findClosestClusters(double[][] distMat) {
    int n = distMat.length;
    double minDist = Double.MAX_VALUE;
    int clusterA = -1, clusterB = -1;

    for (int i = 0; i < n; i++) {
        if (clusters.get(i).isEmpty()) continue;
        for (int j = i + 1; j < n; j++) {
            if (clusters.get(j).isEmpty()) continue;
            if (distMat[i][j] < minDist) {
                minDist = distMat[i][j];
                clusterA = i;
                clusterB = j;
            }
        }
    }

    System.out.println("\nClosest clusters:");
    System.out.println("Cluster " + clusters.get(clusterA) + " and Cluster " + clusters.get(clusterB) +
                       " = Distance: " + String.format("%.2f", minDist));

    return new int[]{clusterA, clusterB};
}



   public void mergeClusters(int idxA, int idxB) {
   
    clusters.get(idxA).addAll(clusters.get(idxB));
    
    
    clusters.set(idxB, new ArrayList<>());
    
    System.out.println("\nMerged Cluster: " + clusters.get(idxA));
     updateDistMat();

    printDistMat(distMat);
}

public void updateDistMat() {
    int n = clusters.size();
    double[][] newDistMat = new double[n][n];

    for (int i = 0; i < n; i++) {
        if (clusters.get(i).isEmpty()) continue;

        for (int j = 0; j < n; j++) {
            if (clusters.get(j).isEmpty()) continue;

            if (i == j) {
                newDistMat[i][j] = 0.0;
                continue;
            }

            
            double result;
            int count = 0;

            if (linkageType.equalsIgnoreCase("single")) result = Double.MAX_VALUE;
            else if (linkageType.equalsIgnoreCase("complete")) result = Double.MIN_VALUE;
            else result = 0.0;

            for (int p1 : clusters.get(i)) {
                for (int p2 : clusters.get(j)) {
                    double d = origDistMat[p1][p2];
                    if (linkageType.equalsIgnoreCase("single")) result = Math.min(result, d);
                    else if (linkageType.equalsIgnoreCase("complete")) result = Math.max(result, d);
                    else { 
                        result += d;
                        count++;
                    }
                }
            }

            if (linkageType.equalsIgnoreCase("average") && count > 0)
                result /= count;

            newDistMat[i][j] = result;
        }
    }

    distMat = newDistMat;
}




public void hierarchicalClustering(){
    int n = clusters.size();
    while(true){
       
        int count = 0;
        for(List<Integer> c : clusters) if(!c.isEmpty()) count++;
        if(count <= 1) break;  

        // calcDistMat();
        int arr[] = findClosestClusters(distMat);
        mergeClusters(arr[0], arr[1]);
    }
}




    public static void main(String[] args) {

        hierarchical_Clustering h = new hierarchical_Clustering();

        h.csvReader();
        h.getLinkageType();
        h.initClusters();
        System.out.println("\nInitial Distance Matrix from Multi-Dimensional Data : ");
        h.calcDistMat();
        h.printDistMat(h.distMat);
         h.hierarchicalClustering();
        System.out.println("\n\n\nFinal Cluster:");
        System.out.println(h.clusters.get(0)); 

       

        // System.out.println();
    }
}


