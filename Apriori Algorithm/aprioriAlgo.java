
import java.io.*;
import java.util.*;

class Pair{
    int freq;
    double support;

    Pair(int freq,double support){
        this.freq = freq;
        this.support = support;
    }
}

public class aprioriAlgo{

    static Scanner in = new Scanner(System.in);

    static List<List<String>> transactions = new ArrayList<>();
    static Set<String> uniqueItems = new HashSet<>();
    static float minSupport = 30.0f;
    static float minConfidence = 80.0f;
    static List<String> frequentItemSet = new ArrayList<>();
    static boolean stop = false;


    public static String inputCsvFileName(){
        System.out.print("\n Enter CSV File Name : ");
        String csvName = in.nextLine();

        return csvName;
    }

   public static void readCsvData(String csvName) {
        String line;
        try (BufferedReader br = new BufferedReader(new FileReader(csvName))) {
            br.readLine(); 
            Set<String> set = new HashSet<>();

            while ((line = br.readLine()) != null) {
                int comma = line.indexOf(',');
                if (comma != -1) {
                    String[] items = line.substring(comma + 1).replaceAll("\"", "").split(",");
                    transactions.add(Arrays.asList(items));

                    for(String item : items) set.add(item);
                }
            }

            for(String item : set) frequentItemSet.add(item);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // public static void  firstItemSetGeneration(Set<String> items){
    //     Map<String,Integer> map = new HashMap<>();
    //     int totCnt = 0; 

    //     for(List<String> candidates : transactions){
    //         for(String candidate : candidates){
    //             // System.out.print(candidate);
    //             map.put(candidate,map.getOrDefault(candidate, 0)+1);
    //             totCnt++;
    //         }
    //     }

    //     // System.out.println(map);

    //     System.out.println("\n..... ItemSet-1 Support ...... \n");
    //     System.out.println("Item      Support(%)");



    //     for(String key : map.keySet()){
    //         // System.out.println(map.get(key) + " " + totCnt);
    //         float support = ((float)map.get(key) / transactions.size() ) * 100;
    //         // System.out.println(key + "        " + support);
    //            System.out.printf("%-10s %7.2f\n", key, support);

    //         if(support>= minSupport) frequentItemSet.add(key);
    //     }

    //     System.out.println("\nFrequent ItemSet (min support " + minSupport+ ")");
    //     StringBuilder str = new StringBuilder();

    //     for(String prev : frequentItemSet){
    //         str.append(prev).append(',');
    //     }

    //     if(str.length()>0) str.deleteCharAt(str.length()-1);

    //     System.out.println("{ " + str + " } \n");
    // }

    public static void allSubsets(int i,List<List<String>> res,List<String> subset){
        
        if(i==frequentItemSet.size()) {
            res.add(new ArrayList<>(subset));
            return;
        }

        // System.out.println(subset);
        subset.add(frequentItemSet.get(i));
        allSubsets(i+1, res, subset);

        subset.remove(subset.size()-1);
        allSubsets(i+1, res, subset);
      }

    public static void itemSetGeneration(int size){
        Set<String> set = new HashSet<>();
        List<String> candidates = new ArrayList<>();

        List<List<String>> res = new ArrayList<>();

        allSubsets(0, res, new ArrayList<>());
        // System.out.println(res);

        List<String> newCandidateSet = new ArrayList<>();

        for(List<String> subsets : res){
           if(subsets.size()==size){
                StringBuilder str = new StringBuilder();

                for(String item : subsets){
                    str.append(item).append(',');
                }

                str.deleteCharAt(str.length()-1);

                newCandidateSet.add(str.toString());
           }
        }

        validateItemSet(newCandidateSet,size);

        // System.out.println(newCandidateSet);
    }

    public static int searchCandidateInTrasactions(String[] candidate){
        int count = 0;

        for(List<String> transaction : transactions){
            int cnt = 0;
            for(String can : candidate){
                 if(transaction.contains(can)) cnt++;
            }

            if(candidate.length == cnt) count++;
        }

        return count;
    }

    public static void validateItemSet(List<String> newCandidateSet,int size){

        Map<String,Pair> supportMap = new HashMap<>();
        int totalCount = transactions.size();

        boolean flag = true;
        for(String candidates : newCandidateSet){
            String candidate[] = candidates.split(",");

            // System.out.println(candidates + "    " + searchCandidateInTrasactions(candidate));
            int count = searchCandidateInTrasactions(candidate);
            if((double)((double) count/totalCount)*100>=minSupport) flag = false;
            Pair p = new Pair(count,(double)((double) count/totalCount)*100);
            supportMap.put(candidates,p);
        }

        // System.out.println(supportMap);

        if(flag) stop = true;
    

        if(!stop) printSupportCandidateGeneration(supportMap,size);
    }

    public static void printSupportCandidateGeneration(Map<String,Pair> supportMap,int version){

        System.out.println("\n..... ItemSet-" + version + " Support ...... \n");
        System.out.printf("%-20s %-15s %-10s%n", "Item", "Frequency", "Support(%)");



        // for(String key : supportMap.keySet()){
            
        //     if(support>= minSupport) frequentItemSet.add(key);
        // }

        // List<String> validItemSet = new ArrayList<>();

        frequentItemSet.clear();
        HashSet<String> set = new HashSet<>();

        for(String key : supportMap.keySet()){
            int freq = supportMap.get(key).freq;
            double support = supportMap.get(key).support;

            if(support>=minSupport) {
                String[] items = key.split(",");

                for(String item : items) set.add(item);
            }

            System.out.printf("%-20s %-15d %-10.2f%n", key, freq, support);
        }

        for(String item : set) frequentItemSet.add(item);

        System.out.println("\nFrequent ItemSet (min support " + minSupport+ ")");
        StringBuilder str = new StringBuilder();

        for(String prev : frequentItemSet){
            str.append(prev).append(',');
        }

        if(str.length()>0) str.deleteCharAt(str.length()-1);

        System.out.println("{ " + str + " } \n");

    }

    public static void calculateConfidence(){
        
        System.out.println("\n\n..................... Confidence (" + minConfidence + ") .....................\n");

        int size = frequentItemSet.size();
         Set<String> set = new HashSet<>();
        List<String> candidates = new ArrayList<>();

        List<List<String>> res = new ArrayList<>();

        allSubsets(0, res, new ArrayList<>());
        // System.out.println(res);

        List<String> newCandidateSet = new ArrayList<>();

        String globalSubset = "";
        for(List<String> subsets : res){
            if(subsets.size() == size) {

                 StringBuilder str = new StringBuilder();

                for(String item : subsets){
                    str.append(item).append(',');
                }

                if(str.length()>0) str.deleteCharAt(str.length()-1);

                globalSubset = str.toString();
            }

           if(subsets.size()!=size && subsets.size()>0){
                StringBuilder str = new StringBuilder();

                for(String item : subsets){
                    str.append(item).append(',');
                }

                if(str.length()>0) str.deleteCharAt(str.length()-1);

                newCandidateSet.add(str.toString());
           }
        }

        Map<Integer,List<String>> map = new HashMap<>();

        System.out.println("Non-Empty possible subsets -> ");
        // System.out.println(newCandidateSet);
        for(String subset : newCandidateSet){

            int s = subset.split(",").length;
            if(!map.containsKey(s)) map.put(s,new ArrayList<>());
            map.get(s).add(subset);

            System.out.println("{" + subset + "}");
        }

        // System.out.println(map);

        Map<String,Double> supportMap = new HashMap<>();

        double globalSupport = (double)searchCandidateInTrasactions(globalSubset.split(","))/transactions.size() *100;
        for(String subset : newCandidateSet){
            String sub[] = subset.split(",");
            int count = searchCandidateInTrasactions(sub);
            supportMap.put(subset,(double) count/transactions.size()*100);
        }

        // System.out.println(supportMap);

        List<String> oneLength = new ArrayList<>();
        List<String> twoLength = new ArrayList<>();

        for(int key : map.keySet()){
            if(key == 1) oneLength = new ArrayList<>(map.get(key));
            else twoLength = new ArrayList<>(map.get(key));
        }

        // System.out.println(oneLength + "      " + twoLength);

        System.out.println("\n\n .......... Generating possible association rules .......... \n");

        int cnt = 1;
        for(String items1 : oneLength){
            for(String items2 : twoLength){

                if(!items2.contains(items1)){

                    System.out.println("\nRule-" + cnt +  "  {" + items1 + "}" + " --> " + "{" + items2 + "}");
                    double confidence = (double) (globalSupport/supportMap.get(items1))*100;
                    // System.out.println("\nCount = " + supportMap.get(items1));
                    System.out.println("Confidence = " + String.format("%.2f",confidence));
                    cnt++;

                    if(confidence >= minConfidence) System.out.println("Valid....."); 
                   else  System.out.println("Invalid.....");
                }

                if(!items2.contains(items1)){

                 System.out.println("\nRule-" + cnt +  "  {" + items2 + "}" + " --> " + "{" + items1 + "}");
                 double confidence = (double) (globalSupport/supportMap.get(items2))*100;
                    // System.out.println("\nCount = " + supportMap.get(items2));

                 System.out.println("Confidence = " + String.format("%.2f",confidence));
                 cnt++;
                    
                   if(confidence >= minConfidence) System.out.println("Valid....."); 
                   else  System.out.println("Invalid.....");


                }
            }
        }
    }

    public static void main(String args[]){
        System.out.println("\n......................... Apriori Algorithm .........................");

        String csvName = inputCsvFileName();
        // String csvName = "Groceries_dataset.csv";

        System.out.print("Enter minimum support : ");
        minSupport = in.nextFloat();

        System.out.print("Enter minimum confidence : ");
        minConfidence = in.nextFloat();
        
        readCsvData(csvName);
        // System.out.println(transactions);

        for (List<String> transaction : transactions) {
            uniqueItems.addAll(transaction);
        }          

        // firstItemSetGeneration(uniqueItems);

        // itemSetGeneration(1);
        // itemSetGeneration(2);
        // itemSetGeneration(3);
        // itemSetGeneration(4);
        // itemSetGeneration(5);

        // System.out.print(uniqueItems);

        int counter = 1;
        while(!stop) {
            itemSetGeneration(counter);
            counter++;
        }

        System.out.println("Stopping ..... \nFinal Frequent ItemSet Found ..... ");

        calculateConfidence();
    }
}