package com.blongho.householdexpenses.util;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.icu.lang.UProperty;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.RecyclerView.ViewHolder;
import com.blongho.householdexpenses.R;

public class SwipeItemHelper extends ItemTouchHelper.SimpleCallback {

  private final Direction direction;
  private Paint paint;
  private ColorDrawable background;
  private int backgroundColor;
  private Drawable icon;
  private int intrinsicWidth;
  private int intrinsicHeight;

  protected SwipeItemHelper(final Context context, final Direction direction) {
    super(ItemTouchHelper.LEFT, ItemTouchHelper.RIGHT);
    background = new ColorDrawable();
    this.direction = direction;
    switch (direction) {
      case LEFT:
        backgroundColor = context.getResources().getColor(R.color.colorError);
        icon = ContextCompat.getDrawable(context, R.drawable.ic_delete);
        break;
      case RIGHT:
        backgroundColor = context.getResources().getColor(R.color.colorGood);
        icon = ContextCompat.getDrawable(context, R.drawable.ic_add_to_list);
        break;

    }
    paint = new Paint();
    paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
    if (icon != null) {
      intrinsicWidth = icon.getIntrinsicWidth();
      intrinsicHeight = icon.getIntrinsicHeight();
    }
  }

  public SwipeItemHelper(final Context applicationContext) {
    super(ItemTouchHelper.UP, ItemTouchHelper.DOWN);
    direction=null;
  }


  @Override
  public int getMovementFlags(@NonNull final RecyclerView recyclerView,
      @NonNull final ViewHolder viewHolder) {
    switch (direction) {
      case LEFT:
        return makeMovementFlags(0, ItemTouchHelper.LEFT);
      case RIGHT:
        return makeMovementFlags(0, ItemTouchHelper.RIGHT);
    }
    return makeMovementFlags(0, ItemTouchHelper.UP | ItemTouchHelper.DOWN);
  }

  /**
   * Called when ItemTouchHelper wants to move the dragged item from its old position to the new
   * position.
   * <p>
   * If this method returns true, ItemTouchHelper assumes {@code viewHolder} has been moved to the
   * adapter position of {@code target} ViewHolder ({@link ViewHolder#getAdapterPosition()
   * ViewHolder#getAdapterPosition()}).
   * <p>
   * If you don't support drag & drop, this method will never be called.
   *
   * @param recyclerView The RecyclerView to which ItemTouchHelper is attached to.
   * @param viewHolder The ViewHolder which is being dragged by the user.
   * @param target The ViewHolder over which the currently active item is being dragged.
   * @return True if the {@code viewHolder} has been moved to the adapter position of {@code
   * target}.
   * @see #onMoved(RecyclerView, ViewHolder, int, ViewHolder, int, int, int)
   */
  @Override
  public boolean onMove(@NonNull final RecyclerView recyclerView,
      @NonNull final ViewHolder viewHolder,
      @NonNull final ViewHolder target) {
    return false;
  }

  /**
   * Returns the fraction that the user should move the View to be considered as swiped. The
   * fraction is calculated with respect to RecyclerView's bounds.
   * <p>
   * Default value is .5f, which means, to swipe a View, user must move the View at least half of
   * RecyclerView's width or height, depending on the swipe direction.
   *
   * @param viewHolder The ViewHolder that is being dragged.
   * @return A float value that denotes the fraction of the View size. Default value is .5f .
   */
  @Override
  public float getSwipeThreshold(@NonNull final ViewHolder viewHolder) {
    return 0.7f;
  }

  /**
   * Implement logic of on Swipe in required location
   *
   * @param viewHolder The recycler view viewHolder
   * @param direction the direction of swipe
   */
  @Override
  public void onSwiped(@NonNull final ViewHolder viewHolder, final int direction) {

  }

  @Override
  public void onMoved(@NonNull final RecyclerView recyclerView,
      @NonNull final ViewHolder viewHolder,
      final int fromPos, @NonNull final ViewHolder target, final int toPos, final int x,
      final int y) {
    super.onMoved(recyclerView, viewHolder, fromPos, target, toPos, x, y);
  }


  @Override
  public void onChildDraw(@NonNull final Canvas c, @NonNull final RecyclerView recyclerView,
      @NonNull final ViewHolder viewHolder, final float dX, final float dY, final int actionState,
      final boolean isCurrentlyActive) {
    View itemView = viewHolder.itemView;
    int itemHeight = itemView.getHeight();

    boolean isCancelled = dX == 0 && !isCurrentlyActive;

    if (isCancelled) {
      clearCanvas(c, itemView.getRight() + dX, (float) itemView.getTop(),
          (float) itemView.getRight(), (float) itemView.getBottom());
      super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
      return;
    }

    background.setColor(backgroundColor);
    background.setBounds(itemView.getRight() + (int) dX, itemView.getTop(), itemView.getRight(),
        itemView.getBottom());
    background.draw(c);

    int deleteIconTop = itemView.getTop() + (itemHeight - intrinsicHeight) / 2;
    int deleteIconMargin = (itemHeight - intrinsicHeight) / 2;
    int deleteIconLeft = itemView.getRight() - deleteIconMargin - intrinsicWidth;
    int deleteIconRight = itemView.getRight() - deleteIconMargin;
    int deleteIconBottom = deleteIconTop + intrinsicHeight;

    icon.setBounds(deleteIconLeft, deleteIconTop, deleteIconRight, deleteIconBottom);
    icon.draw(c);
    super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
  }


  private void clearCanvas(Canvas c, Float left, Float top, Float right, Float bottom) {
    c.drawRect(left, top, right, bottom, paint);
  }

  public enum Direction {
    LEFT,
    RIGHT
  }
}
