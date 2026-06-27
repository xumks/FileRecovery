package com.file.app.ui.activity.problem;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.ListView;

import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import com.file.app.R;
import com.file.app.event.NetEvent;
import com.file.app.model.Problem;
import com.file.app.ui.activity.WebActivity;
import com.file.app.ui.fragment.help.HelpItem;
import com.file.app.uibase.BaseActivity;

/***
 * 问题列表
 */
public class ProblemActivity extends BaseActivity {
    ProblemAdapter problemAdapter;
    ListView problemView =null;
    ImageView no_list;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_problem);
        onInit();
    }

    void onInit(){
        AppCompatTextView txt_title = findViewById(R.id.txt_title);
        txt_title.setText("常见问题");

        AppCompatImageView but_left = findViewById(R.id.but_left);
        but_left.setVisibility(View.VISIBLE);
        but_left.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onKeyBack();
            }
        });

        no_list = findViewById(R.id.no_list);
        problemView =findViewById(R.id.problem_list);
        problemAdapter = new ProblemAdapter(this);
        problemView.setAdapter(problemAdapter);
        setList();
        problemView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
//                ProblemItem item = (ProblemItem) adapterView.getItemAtPosition(i);
//                WebActivity.openWebView(ProblemActivity.this,null,  item.getContent(), item.getTitle());
            }
        });

        Problem.onGetProblem(ProblemActivity.this,problemAdapter, new NetEvent() {
            @Override
            public void onLoad(int state,String msg) {
                setList();
            }
        });
    }

    void setList(){
        int size = problemAdapter.getCount();
        if(size<=0){
            problemView.setVisibility(View.GONE);
            no_list.setVisibility(View.VISIBLE);
        }else{
            no_list.setVisibility(View.GONE);
            problemView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onKeyBack() {
        onFinishActivity();
    }




}
