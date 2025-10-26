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

public class k_Means {
    List<Data> data = new ArrayList<>();

    List<Pair> centeroids = new ArrayList<>();
    List<List<Integer>> dataInsideClusters = new ArrayList<>();
    // List<Integer> dist = new ArrayList<>();
    Scanner sc = new Scanner(System.in);
    String csvName;
    int clusters;
    boolean isStop = false;
    int noColumns = 0;
     List<Integer> selectedColumnNumbers;

    public void csvReader(){
        System.out.println("\n .................. K-Means Algorithm .................. \n");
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

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void selectClusters(){
        System.out.print("\nEnter number of cluesters  (2-"+  (data.get(0).data.size()-1) + ")  : ");
        clusters = sc.nextInt();
        // System.out.println("Clusters : "+clusters);
    }

    public void selectRandomCenteroids(){
        Random rand = new Random();
        Set<Integer> selectedRows = new HashSet<>();

        int index = 0;
        while (centeroids.size() < clusters) {
            int randomIndex = rand.nextInt(data.get(0).data.size()); 

            if (!selectedRows.contains(randomIndex)) {
                selectedRows.add(randomIndex);

                List<Double> tmpCentroid = getRow(randomIndex); 
                centeroids.add(new Pair(index, tmpCentroid));
                index++;
            }
        }
        //     int randomIndex = rand.nextInt(data.size());

        //     if(!set.contains(data.get(randomIndex).data)){
        //         set.add(data.get(randomIndex).data);
        //         centeroids.add(new Pair(randomIndex, data.get(randomIndex).data));
        //     }
        // }

        System.out.println("\nRandom selected centeroids : ");


        for(Pair centeroid : centeroids){
            System.out.println("centeroid (" + centeroid.index + ") : " + centeroid.value);
         
        }
        
        // while(!set.isEmpty()){
        //     centeroids.add(set.);
        // }
        // System.out.println(set);
    }

   


    public double  ecludianDistance(List<Double> a,List<Double> b){
        double sum = 0;

        for(int i=0;i<a.size();i++){
            sum += Math.pow(a.get(i)-b.get(i),2);
        }

        return Math.sqrt(sum);
    }

    

    List<Double> getRow(int rowIndex){
        List<Double> row = new ArrayList<>();
        for(Data colData : data){
            row.add(colData.data.get(rowIndex));
        }

        return row;
    }

    public void findCenteroidsClosetPts() {
       
        dataInsideClusters.clear();
        for (int i = 0; i < clusters; i++) {
            dataInsideClusters.add(new ArrayList<>());
        }

        printDistMat();


        int numPoints = data.get(0).data.size();

        for(int pointIdx=0;pointIdx<numPoints;pointIdx++){
            List<Double> point = getRow(pointIdx);

             double minDist = Double.MAX_VALUE;
            int bestCentroid = -1;

            for (int i = 0; i < centeroids.size(); i++) {
                double dist = ecludianDistance(point, centeroids.get(i).value);
                if (dist < minDist) {
                    minDist = dist;
                    bestCentroid = i;
                }
            }

            dataInsideClusters.get(bestCentroid).add(pointIdx);
        }
    // updateClusterCenteroids();
}

public void printDistMat() {
    int numPoints = data.get(0).data.size();
    int numDims = data.size();


    System.out.println("\nDistance Matrix : ");
 
    
   
    System.out.print(String.format("%-24s", "Data Point"));
    for (int j = 0; j < centeroids.size(); j++) {
        System.out.print(String.format("%-27s", "Centroid-" + j));
    }
    System.out.println();

  

   
    for (int pointIdx = 0; pointIdx < numPoints; pointIdx++) {
        List<Double> point = getRow(pointIdx);


        System.out.print(String.format("%-25s", point.toString())); 
        
        for (int i = 0; i < centeroids.size(); i++) {
            double dist = ecludianDistance(point, centeroids.get(i).value);
            System.out.print(String.format("%-25.4f", dist));
        }

        System.out.println();
    }
}


public void printDataInsideCluster(int iteration) {
    System.out.println("\nIteration " + iteration + " clusters:");
    for (int i = 0; i < clusters; i++) {
        System.out.print("Centroid-" + i + " : ");
        for (int idx : dataInsideClusters.get(i)) {
            System.out.print(getRow(idx) + " ");
        }
        System.out.println();
    }
}



public void updateClusterCenteroids() {
    for (int i = 0; i < clusters; i++) {
        List<Double> newCentroid = new ArrayList<>();
        int numDims = data.size(); 

        
        for (int d = 0; d < numDims; d++) newCentroid.add(0.0);

        int clusterSize = dataInsideClusters.get(i).size();
        if (clusterSize == 0) continue;

       
        for (int idx : dataInsideClusters.get(i)) {
           List<Double> row = getRow(idx);

            for (int d = 0; d < numDims; d++) {
                newCentroid.set(d, newCentroid.get(d) + row.get(d));
            }
        }

      
        for (int d = 0; d < numDims; d++) {
            newCentroid.set(d, newCentroid.get(d) / clusterSize);
        }

      
        centeroids.get(i).value = newCentroid;
    }

    System.out.println("\nUpdated centroids:");
    for (int i = 0; i < centeroids.size(); i++) {
        System.out.println("Centroid-" + i + " : " + centeroids.get(i).value);
    }
}

  public void k_means() {
    boolean changed = true;
    int iteration = 1;
    int maxIteration = 500;

    while (changed) {

        if(iteration > maxIteration) {
            System.out.println("\n\nReached max iteration...");
            break;
        }
        
        findCenteroidsClosetPts(); 
         printDataInsideCluster(iteration);

       
       List<List<Double>> oldCentroids = new ArrayList<>();

        for (Pair p : centeroids) oldCentroids.add(new ArrayList<>(p.value));

        updateClusterCenteroids();  

       
        changed = false;
        for (int i = 0; i < centeroids.size(); i++) {
            if (!centeroids.get(i).value.equals(oldCentroids.get(i))) {
                changed = true;
                break;
            }
        }

        iteration++;
    }

    System.out.println("\nK-Means clustering finished!");
}


    public static void main(String[] args) {

        k_Means k = new k_Means();
        k.csvReader();

        k.selectClusters();

        k.selectRandomCenteroids();

        k.k_means();

        // System.out.println(k.centeroids);


        // System.out.println();
    }
}


