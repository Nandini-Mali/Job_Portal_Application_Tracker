package com.nexora.jobportal.ui.common;

import java.awt.Component;
import java.sql.SQLException;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;

import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JProgressBar;
import javax.swing.SwingWorker;

import com.nexora.jobportal.util.AnalyticsLogger;
import com.nexora.jobportal.util.ErrorDialog;

/** Runs database work off the Event Dispatch Thread with loading bar, disabled buttons and Retry. */
public final class AsyncRunner {

    private static final int TIMEOUT_SECONDS = 15;
    private static final ExecutorService POOL = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "db-worker");
        t.setDaemon(true);
        return t;
    });

    @FunctionalInterface
    public interface Task<T> {
        T run() throws Exception;
    }

    private AsyncRunner() {
    }

    public static <T> void run(Component parent, JProgressBar bar, JComponent[] controls,
                               Task<T> task, Consumer<T> onSuccess) {
        setBusy(bar, controls, true);
        new SwingWorker<T, Void>() {

            @Override
            protected T doInBackground() throws Exception {
                Callable<T> call = task::run;
                Future<T> future = POOL.submit(call);
                try {
                    return future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
                } catch (TimeoutException e) {
                    future.cancel(true);
                    throw new IllegalStateException("The operation took too long.", e);
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    if (cause instanceof Exception) {
                        throw (Exception) cause;
                    }
                    throw e;
                }
            }

            @Override
            protected void done() {
                setBusy(bar, controls, false);
                try {
                    onSuccess.accept(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    fail(parent, bar, controls, task, onSuccess, e.getCause());
                }
            }
        }.execute();
    }

    private static <T> void fail(Component parent, JProgressBar bar, JComponent[] controls,
                                 Task<T> task, Consumer<T> onSuccess, Throwable cause) {
        if (cause instanceof IllegalArgumentException) {
            ErrorDialog.showError(parent, cause.getMessage());
            return;
        }
        if (cause instanceof Exception) {
            AnalyticsLogger.error("Operation failed", (Exception) cause);
        }
        String message = "Something went wrong. Please try again.";
        if (cause instanceof SQLException) {
            message = "Could not reach the database.";
        } else if (cause instanceof IllegalStateException && cause.getMessage() != null) {
            message = cause.getMessage();
        }
        Object[] options = {"Retry", "Cancel"};
        int choice = JOptionPane.showOptionDialog(parent, message + "\nWould you like to try again?",
                "Error", JOptionPane.DEFAULT_OPTION, JOptionPane.ERROR_MESSAGE, null, options, options[0]);
        if (choice == 0) {
            run(parent, bar, controls, task, onSuccess);
        }
    }

    private static void setBusy(JProgressBar bar, JComponent[] controls, boolean busy) {
        if (bar != null) {
            bar.setVisible(busy);
        }
        for (JComponent c : controls) {
            c.setEnabled(!busy);
        }
    }
}