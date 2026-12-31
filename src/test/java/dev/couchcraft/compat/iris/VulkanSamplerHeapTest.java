package dev.couchcraft.compat.iris;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import sun.misc.Unsafe;

/** Without a graphics card there is no heap, but what it remembers can be looked at. Iris is only there when compatTest runs. */
@Tag("compat")
class VulkanSamplerHeapTest {
	private static final String HEAP = "net.irisshaders.iris.vulkan.VulkanSamplerHeap";
	private static final long HANDLE = 0x1234L;

	private Object frame;
	private Object texture;

	@BeforeEach
	void aFrameOfAHeap() throws ReflectiveOperationException {
		Field unsafe = Unsafe.class.getDeclaredField("theUnsafe");
		unsafe.setAccessible(true);
		Class<?> heapClass = Class.forName(HEAP);
		Object heap = ((Unsafe)unsafe.get(null)).allocateInstance(heapClass);
		Field buffers = heapClass.getDeclaredField("buffers");
		buffers.setAccessible(true);
		buffers.set(heap, new ArrayList<>());
		Constructor<?> newFrame = Class.forName(HEAP + "$Frame").getDeclaredConstructor(heapClass, long.class);
		newFrame.setAccessible(true);
		this.frame = newFrame.newInstance(heap, 1L);
		// An image, in the first place of its kind.
		this.texture = Class.forName(HEAP + "$DescriptorWrite").getConstructors()[0].newInstance(0, 1, 2, HANDLE, 0L, 1, null);
	}

	@Test
	void aTextureIsWrittenOnceInASubmission() throws ReflectiveOperationException {
		this.begin(1L);
		this.write();
		this.sendToTheGraphicsCard();
		this.write();
		assertEquals(0, this.remembered("pending").size());
	}

	/** The driver gives the handle of a destroyed texture to another one. */
	@Test
	void aTextureWithTheHandleOfAnOldOneIsWrittenInTheNextSubmission() throws ReflectiveOperationException {
		this.begin(1L);
		this.write();
		this.sendToTheGraphicsCard();
		this.begin(4L);
		this.write();
		assertEquals(1, this.remembered("pending").size());
	}

	private void begin(final long submission) throws ReflectiveOperationException {
		Method begin = this.frame.getClass().getDeclaredMethod("begin", long.class);
		begin.setAccessible(true);
		begin.invoke(this.frame, submission);
	}

	private void write() throws ReflectiveOperationException {
		Method write = this.frame.getClass().getDeclaredMethod("write", this.texture.getClass());
		write.setAccessible(true);
		write.invoke(this.frame, this.texture);
	}

	/** What flushDescriptors does after telling the driver. */
	private void sendToTheGraphicsCard() throws ReflectiveOperationException {
		this.remembered("written").putAll(this.remembered("pending"));
		this.remembered("pending").clear();
	}

	@SuppressWarnings("unchecked")
	private Map<Long, Object> remembered(final String field) throws ReflectiveOperationException {
		Field map = this.frame.getClass().getDeclaredField(field);
		map.setAccessible(true);
		return (Map<Long, Object>)map.get(this.frame);
	}
}
