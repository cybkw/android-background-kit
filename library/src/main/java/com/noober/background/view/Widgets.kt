package com.noober.background.view

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.*
import androidx.appcompat.widget.*
import androidx.constraintlayout.helper.widget.Flow
import androidx.constraintlayout.helper.widget.Layer
import androidx.constraintlayout.widget.ConstraintLayout
import com.noober.background.BackgroundFactory

// 分别委托父类的双参和三参构造，保留 AppCompat 的默认主题样式。
open class BLButton : AppCompatButton {
    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        BackgroundFactory.setViewBackground(context, attrs, this)
    }
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        BackgroundFactory.setViewBackground(context, attrs, this, defStyleAttr)
    }
}

open class BLCheckBox : AppCompatCheckBox {
    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        BackgroundFactory.setViewBackground(context, attrs, this)
    }
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        BackgroundFactory.setViewBackground(context, attrs, this, defStyleAttr)
    }
}

open class BLConstraintLayout : ConstraintLayout {
    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        BackgroundFactory.setViewBackground(context, attrs, this)
    }
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        BackgroundFactory.setViewBackground(context, attrs, this, defStyleAttr)
    }
}

open class BLEditText : AppCompatEditText {
    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        BackgroundFactory.setViewBackground(context, attrs, this)
    }
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        BackgroundFactory.setViewBackground(context, attrs, this, defStyleAttr)
    }
}

open class BLFlow : Flow {
    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        BackgroundFactory.setViewBackground(context, attrs, this)
    }
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        BackgroundFactory.setViewBackground(context, attrs, this, defStyleAttr)
    }
}

open class BLFrameLayout : FrameLayout {
    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        BackgroundFactory.setViewBackground(context, attrs, this)
    }
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        BackgroundFactory.setViewBackground(context, attrs, this, defStyleAttr)
    }
}

open class BLGridLayout : GridLayout {
    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        BackgroundFactory.setViewBackground(context, attrs, this)
    }
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        BackgroundFactory.setViewBackground(context, attrs, this, defStyleAttr)
    }
}

open class BLGridView : GridView {
    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        BackgroundFactory.setViewBackground(context, attrs, this)
    }
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        BackgroundFactory.setViewBackground(context, attrs, this, defStyleAttr)
    }
}

open class BLImageButton : AppCompatImageButton {
    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        BackgroundFactory.setViewBackground(context, attrs, this)
    }
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        BackgroundFactory.setViewBackground(context, attrs, this, defStyleAttr)
    }
}

open class BLImageView : AppCompatImageView {
    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        BackgroundFactory.setViewBackground(context, attrs, this)
    }
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        BackgroundFactory.setViewBackground(context, attrs, this, defStyleAttr)
    }
}

open class BLLayer : Layer {
    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        BackgroundFactory.setViewBackground(context, attrs, this)
    }
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        BackgroundFactory.setViewBackground(context, attrs, this, defStyleAttr)
    }
}

open class BLLinearLayout : LinearLayout {
    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        BackgroundFactory.setViewBackground(context, attrs, this)
    }
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        BackgroundFactory.setViewBackground(context, attrs, this, defStyleAttr)
    }
}

open class BLListView : ListView {
    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        BackgroundFactory.setViewBackground(context, attrs, this)
    }
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        BackgroundFactory.setViewBackground(context, attrs, this, defStyleAttr)
    }
}

open class BLRadioButton : AppCompatRadioButton {
    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        BackgroundFactory.setViewBackground(context, attrs, this)
    }
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        BackgroundFactory.setViewBackground(context, attrs, this, defStyleAttr)
    }
}

open class BLRadioGroup : RadioGroup {
    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        BackgroundFactory.setViewBackground(context, attrs, this)
    }
}

open class BLRelativeLayout : RelativeLayout {
    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        BackgroundFactory.setViewBackground(context, attrs, this)
    }
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        BackgroundFactory.setViewBackground(context, attrs, this, defStyleAttr)
    }
}

open class BLScrollView : ScrollView {
    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        BackgroundFactory.setViewBackground(context, attrs, this)
    }
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        BackgroundFactory.setViewBackground(context, attrs, this, defStyleAttr)
    }
}

open class BLTextView : AppCompatTextView {
    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        BackgroundFactory.setViewBackground(context, attrs, this)
    }
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        BackgroundFactory.setViewBackground(context, attrs, this, defStyleAttr)
    }
}

open class BLView : View {
    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        BackgroundFactory.setViewBackground(context, attrs, this)
    }
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        BackgroundFactory.setViewBackground(context, attrs, this, defStyleAttr)
    }
}

object Const {
    const val BLButton = "com.noober.background.view.BLButton"
    const val BLCheckBox = "com.noober.background.view.BLCheckBox"
    const val BLConstraintLayout = "com.noober.background.view.BLConstraintLayout"
    const val BLEditText = "com.noober.background.view.BLEditText"
    const val BLFlow = "com.noober.background.view.BLFlow"
    const val BLFrameLayout = "com.noober.background.view.BLFrameLayout"
    const val BLGridLayout = "com.noober.background.view.BLGridLayout"
    const val BLGridView = "com.noober.background.view.BLGridView"
    const val BLImageButton = "com.noober.background.view.BLImageButton"
    const val BLImageView = "com.noober.background.view.BLImageView"
    const val BLLayer = "com.noober.background.view.BLLayer"
    const val BLLinearLayout = "com.noober.background.view.BLLinearLayout"
    const val BLListView = "com.noober.background.view.BLListView"
    const val BLRadioButton = "com.noober.background.view.BLRadioButton"
    const val BLRadioGroup = "com.noober.background.view.BLRadioGroup"
    const val BLRelativeLayout = "com.noober.background.view.BLRelativeLayout"
    const val BLScrollView = "com.noober.background.view.BLScrollView"
    const val BLTextView = "com.noober.background.view.BLTextView"
    const val BLView = "com.noober.background.view.BLView"
}
