package ro.pub.cs.systems.eim.practicaltest02.network;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.time.LocalTime;
import java.util.HashMap;

import cz.msebera.android.httpclient.HttpEntity;
import cz.msebera.android.httpclient.HttpResponse;
import cz.msebera.android.httpclient.client.HttpClient;
import cz.msebera.android.httpclient.client.methods.HttpGet;
import cz.msebera.android.httpclient.impl.client.DefaultHttpClient;
import cz.msebera.android.httpclient.util.EntityUtils;
import ro.pub.cs.systems.eim.practicaltest02.general.Constants;
import ro.pub.cs.systems.eim.practicaltest02.general.Utilities;
import ro.pub.cs.systems.eim.practicaltest02.model.BitcoinExchangeInformation;

public class CommunicationThread extends Thread {

    private final ServerThread serverThread;
    private final Socket socket;

    public CommunicationThread(ServerThread serverThread, Socket socket) {
        this.serverThread = serverThread;
        this.socket = socket;
    }

    @Override
    public void run() {
        if (socket == null) {
            Log.e(Constants.TAG, "[COMMUNICATION THREAD] Socket is null!");
            return;
        }
        try {
            BufferedReader bufferedReader = Utilities.getReader(socket);
            PrintWriter printWriter = Utilities.getWriter(socket);

            Log.i(Constants.TAG, "[COMMUNICATION THREAD] Waiting for parameters from client (coin / information type!");
            String coin = bufferedReader.readLine();
            if (coin == null) {
                Log.e(Constants.TAG, "[COMMUNICATION THREAD] Error receiving parameters from client (coin / information type!");
                return;
            }

            HashMap<String, BitcoinExchangeInformation> data = serverThread.getData();
            BitcoinExchangeInformation bitcoinExchangeInformation;
            if (data.containsKey(coin)) {



                //Log.i(Constants.TAG, "last update ul este: " + data.get(coin).getLastUpdate());

//                if (LocalTime.now().plusSeconds(10) < LocalTime.now()){
//
//                }

                Log.i(Constants.TAG, "[COMMUNICATION THREAD] Getting the information from the cache...");

                bitcoinExchangeInformation = data.get(coin);
            } else {

                //data.get(coin).setLastUpdate(LocalTime.now());

                //Log.i(Constants.TAG, "[COMMUNICATION THREAD] Am updatat localTime-ul este: " + data.get(coin).getLastUpdate());

                Log.i(Constants.TAG, "[COMMUNICATION THREAD] Getting the information from the webservice...");
                HttpClient httpClient = new DefaultHttpClient();
                String pageSourceCode = "";
                HttpGet httpGet = new HttpGet(Constants.WEB_SERVICE_ADDRESS + coin);
                HttpResponse httpGetResponse = httpClient.execute(httpGet);
                HttpEntity httpGetEntity = httpGetResponse.getEntity();
                if (httpGetEntity != null) {
                    pageSourceCode = EntityUtils.toString(httpGetEntity);
                }

                Log.i(Constants.TAG, "[COMMUNICATION THREAD] Response from API: " + pageSourceCode);

                JSONObject content = new JSONObject(pageSourceCode);

                Log.i(Constants.TAG, "[COMMUNICATION THREAD] Response from JSON: " + content);



//                JSONArray array1 = content.getJSONArray(Constants.DATA);
//
//                Log.i(Constants.TAG, "[COMMUNICATION THREAD] Response from JSON dupa ce dau getJSONArray: " + array1);
//
//
//                JSONArray weatherArray = content.getJSONArray(Constants.BITCOIN + coin);
//
//                JSONObject weather;
//                StringBuilder condition = new StringBuilder();
//                for (int i = 0; i < weatherArray.length(); i++) {
//                    weather = weatherArray.getJSONObject(i);
//                    condition.append(weather.getString(Constants.MAIN)).append(" : ").append(weather.getString(Constants.DESCRIPTION));
//
//                    if (i < weatherArray.length() - 1) {
//                        condition.append(";");
//                    }
//                }

                JSONObject main = content.getJSONObject(Constants.DATA);

                JSONObject main2 = main.getJSONObject(Constants.BITCOIN + coin);

                Log.i(Constants.TAG, "[COMMUNICATION THREAD] Response from JSON BTC + coin: " + main2);


//                String temperature = main.getString(Constants.TEMP);
//                String pressure = main.getString(Constants.PRESSURE);
//                String humidity = main.getString(Constants.HUMIDITY);
//
//                JSONObject wind = content.getJSONObject(Constants.WIND);
//                String windSpeed = wind.getString(Constants.SPEED);


//                if (main2.has("VALUE")) {
//                    Log.i(Constants.TAG, "[COMMUNICATION THREAD] AM GASIT VALUE");
//                    value = main2.getInt("VALUE");
//                    Log.i(Constants.TAG, "[COMMUNICATION THREAD] AM GASIT VALUE" + value);
//                } else {
//                    Log.e(Constants.TAG, "[COMMUNICATION THREAD] KEY 'VALUE' NOT FOUND!");
//                    value = 0;
//                }

                Integer value = main2.getInt("VALUE");

                String valueString = value.toString();

                bitcoinExchangeInformation = new BitcoinExchangeInformation(valueString);
                serverThread.setData(coin, bitcoinExchangeInformation);

                Log.i(Constants.TAG, "[COMMUNICATION THREAD] AM GASIT VALUE " + valueString);
            }
            if (bitcoinExchangeInformation == null) {
                Log.e(Constants.TAG, "[COMMUNICATION THREAD] Weather Forecast Information is null!");
                return;
            }

            String result = bitcoinExchangeInformation.getValue();
            printWriter.println(result);
            printWriter.flush();
        } catch (IOException | JSONException ioException) {
            Log.e(Constants.TAG, "[COMMUNICATION THREAD] An exception has occurred: " + ioException.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException ioException) {
                Log.e(Constants.TAG, "[COMMUNICATION THREAD] An exception has occurred: " + ioException.getMessage());
            }
        }
    }

}
