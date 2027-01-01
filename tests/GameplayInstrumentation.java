package com.offline.mancala;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.Arrays;

public class GameplayInstrumentation extends Instrumentation {
    private MainActivity activity;
    private GameDialog dialog;
    private float pausedFrame;
    private int[] savedPits;

    @Override public void onCreate(Bundle args){super.onCreate(args);start();}
    private static void check(boolean condition,String message){
        if(!condition)throw new AssertionError(message);
    }
    private void ui(Runnable action){
        // Report assertion failures to the test runner instead of crashing the UI thread.
        final Throwable[] error={null};
        runOnMainSync(()->{try{action.run();}catch(Throwable e){error[0]=e;}});
        if(error[0]!=null)throw new AssertionError(error[0]);
    }
    @Override public void onStart(){
        Bundle report=new Bundle();
        try{
            activity=(MainActivity)startActivitySync(new Intent(getTargetContext(),MainActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            ui(()->{
                activity.begin(2);
                View pit=activity.board.targets[0];
                AccessibilityNodeInfo node=pit.createAccessibilityNodeInfo();
                check(node.getContentDescription().toString().startsWith("Player 1, pit 1, 4 stones"),"Pit label");
                check(node.isClickable() && pit.performAccessibilityAction(AccessibilityNodeInfo.ACTION_CLICK,null),"Sow action");
                dialog=new GameDialog(activity,"Pause test","");
                dialog.show();
                pausedFrame=activity.board.progress;
                savedPits=activity.game.pits.clone();
            });
            Thread.sleep(1900);
            ui(()->{
                check(activity.board.animator.isPaused() && activity.board.progress==pausedFrame,"Frozen animation");
                dialog.dismiss();
            });
            Thread.sleep(2100);
            ui(()->{
                check(!activity.board.animating && Arrays.equals(savedPits,activity.game.pits),"Resume once");
                activity.play(7);
                activity.home();
                activity.showGame();
                check(!activity.status.getText().toString().contains("Sowing"),"Interrupted prompt");
                activity.begin(1);
                activity.game.turn=1;
                activity.schedule();
                dialog=new GameDialog(activity,"Bot pause test","");
                dialog.show();
                savedPits=activity.game.pits.clone();
            });
            Thread.sleep(1500);
            ui(()->{
                check(Arrays.equals(savedPits,activity.game.pits) && !activity.thinking,"Paused bot");
                dialog.dismiss();
            });
            Thread.sleep(1450);
            ui(()->{
                check(!Arrays.equals(savedPits,activity.game.pits),"Bot resumed");
                activity.begin(2);
                activity.game.pits=new int[]{0,0,0,0,0,1,20,1,1,1,1,1,1,21};
                activity.render();
                activity.play(5);
            });
            Thread.sleep(1200);
            ui(()->{
                check(activity.game.over && activity.replay.getVisibility()==View.VISIBLE,"Rematch available");
                activity.replay.performClick();
                check(!activity.game.over && activity.mode==2 && activity.game.pits[0]==4,"Fresh rematch");
            });
            report.putString("stream","PASS: accessible pit, modal pause, interrupted resume, bot pause/resume, rematch.\n");
            finish(Activity.RESULT_OK,report);
        }catch(Throwable error){
            report.putString("stream","FAIL: "+error+"\n");
            finish(Activity.RESULT_CANCELED,report);
        }
    }
}
