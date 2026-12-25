package uz.goldeer.utils;

import java.util.List;

public class DataUtil {

    public static int[] sumAll(int n, List<int[]> data) {
        int[] result = new int[n];
        for (int[] arr : data)
            for (int i = 0; i < n; ++i)
                result[i] += arr[i];
        return result;
    }

}
