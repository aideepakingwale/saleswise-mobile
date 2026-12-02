package com.logicowise.lwsaleswise.utills;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Environment;
import android.support.v4.content.FileProvider;
import android.util.Log;
import android.widget.Toast;

import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.app.AppConfig;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;
import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

import javax.net.ssl.HttpsURLConnection;

/**
 * Created by piyush on 10/18/2016.
 */
public class Webservice extends AsyncTask<String, String, String> {

    onTaskComplete listener;
    HashMap<String, String> postDataParams;
    String TAG, dup_url = "";
    ProgressDialog progress;
    Context context;

    public Webservice(Context context, onTaskComplete listener, HashMap<String, String> postDataParams, String TAG) {
        this.context = context;
        this.listener = listener;
        this.TAG = TAG;
        this.postDataParams = postDataParams;

    }


    @Override
    protected String doInBackground(String... url) {
        return uploadData(url[0], postDataParams, TAG);
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();

            progress = new ProgressDialog(context);
            progress.setMessage("Loading.......");
            progress.setProgressStyle(ProgressDialog.STYLE_SPINNER);
            progress.setCanceledOnTouchOutside(false);
            progress.setIndeterminate(true);
            progress.show();

    }
    @Override
    protected void onPostExecute(String result) {
        super.onPostExecute(result);
        try {
            if (progress.isShowing()) {

                progress.dismiss();
                listener.onTaskCompleted(result, TAG);
            }
            else{
                listener.onTaskCompleted(result, TAG);
            }

        } catch (Exception e) {
            Log.e("ReadJSONFeedTask", e.getLocalizedMessage() + "");
        }

    }
    private String getPostDataString(HashMap<String, String> params) throws UnsupportedEncodingException {
        StringBuilder result = new StringBuilder();
        boolean first = true;
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (first)
                first = false;
            else
                result.append("&");

            result.append(URLEncoder.encode(entry.getKey(), "UTF-8"));
            result.append("=");
            result.append(URLEncoder.encode(entry.getValue() + "", "UTF-8"));
        }

        return result.toString();
    }
    public String uploadData(String requestURL, HashMap<String, String> postDataParams, String TAG) {
        InputStream is = null;
        URL url;
        String response = "";
        OutputStream os=null;
        BufferedWriter writer=null;
        try {
            url = new URL(requestURL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setReadTimeout(120000);
                conn.setConnectTimeout(120000);
                conn.setRequestProperty("Content-Type","application/x-www-form-urlencoded");

                if (postDataParams != null) {
                    conn.setRequestMethod("POST");
                    conn.setDoInput(true);
                    conn.setDoOutput(true);
                    conn.connect();

                    os = conn.getOutputStream();
                    writer = new BufferedWriter(
                            new OutputStreamWriter(os, "UTF-8"));
                    writer.write(getPostDataString(postDataParams));
                    writer.flush();
                    writer.close();
                    os.close();

                } else {
                    conn.setRequestMethod("GET");
                }

                int responseCode = conn.getResponseCode();

            Log.v("responseCode",responseCode+"");

                if (responseCode == HttpsURLConnection.HTTP_OK) {
                    Log.v("conn.getInputStream()","" + conn.getInputStream());
                    String line;
                    InputStream instream = conn.getInputStream();

                    //create pdf file
                    try {
                        String fileName = "";
                        String raw = conn.getHeaderField("Content-Disposition");
                        Log.d("file name " , raw);
                        if(raw != null && raw.indexOf("=") != -1) {
                            fileName = raw.split("=")[1]; //getting value after '='

                            fileName = fileName.replace("\"","");
                            Log.d("fileName", fileName);
                        } else {
                            // fall back to random generated file name?
                            fileName = "SaleInvoice";
                        }

                        //create dir if not exts
                        final String dirPath = Environment.getExternalStorageDirectory().getAbsolutePath() + "/"+ AppConfig.ROOTFOLDERNAME + "/Invoice";
                        File pdfFolder = new File(dirPath);

                        if (!pdfFolder.exists()) {
                            pdfFolder.mkdir();
                            Log.i(TAG, "Pdf Directory created");
                        }
                        else
                        {
                            Log.i(TAG,"already exists");
                        }

                        File file = new File(dirPath,  fileName);

                        FileOutputStream f = new FileOutputStream(file);

                        byte[] buffer = new byte[1024];

                        int length;

                        while ((length = instream.read(buffer)) > 0){
                            //Log.d("myorderdata", String.valueOf(buffer));
                            System.out.println("myorder"+buffer);
                            f.write(buffer, 0, length);
                        }


                        f.flush();
                        f.getFD().sync();
                        f.close();


                        //share csv
                        Uri uri = FileProvider.getUriForFile(context, context.getApplicationContext().getPackageName() + ".provider", file);

                        Intent share = new Intent();
                        share.setAction(Intent.ACTION_SEND);
                        share.setDataAndType(uri, "application/csv");
                        share.putExtra(Intent.EXTRA_STREAM, uri);
                        share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                        try {
                            context.startActivity(share);
                        } catch (android.content.ActivityNotFoundException ex) {
                            Toast.makeText(context, "No compatible App to share this", Toast.LENGTH_LONG).show();
                        }


                    } finally {
                        instream.close();
                    }

                } else {
                    Toast.makeText(context, "Something went wrong Please try again", Toast.LENGTH_SHORT).show();
                    response = "";

                }

        } catch (SocketTimeoutException s) {
            s.printStackTrace();
            cancel(true);
            progress.dismiss();


        } catch (ConnectException e) {
            e.printStackTrace();
            cancel(true);
            progress.dismiss();
        } catch (IOException e) {
            e.printStackTrace();
            cancel(true);
            progress.dismiss();
        } catch (Exception e) {
            cancel(true);
            e.printStackTrace();
            progress.dismiss();
        }
        Log.v(TAG, "Response: " + response);
        return response;
    }

}
