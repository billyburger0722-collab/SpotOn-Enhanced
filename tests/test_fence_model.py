"""Offline upstream fence decoder regression tests; no HA runtime is simulated."""
import base64
import importlib.util
from pathlib import Path
import struct
import unittest

path = Path(__file__).resolve().parents[1] / "custom_components/spoton/fence_model.py"
spec = importlib.util.spec_from_file_location("fence_model", path)
model = importlib.util.module_from_spec(spec)
spec.loader.exec_module(model)


def encoded(points):
    payload = b"".join(struct.pack("<dd", *point) for point in points)
    header = struct.pack("<IIIIIIII", 0x55555555, 7, 32 + len(payload),
                         len(points), 0, 0, 0, 0xAAAAAAAA)
    return base64.b64encode(header + payload).decode()


class FenceTests(unittest.TestCase):
    def test_synthetic_polygon_closes_and_reorders_coordinates(self):
        data = model.build_fence_map_data({"data": encoded([(0, 0), (0, 1), (1, 1)])})
        self.assertTrue(data["geometry_available"])
        self.assertEqual(data["segment_count"], 1)
        coords = data["geojson"]["features"][0]["geometry"]["coordinates"][0]
        self.assertEqual(coords, [[0, 0], [1, 0], [1, 1], [0, 0]])

    def test_missing_malformed_and_truncated_geometry(self):
        for data in [None, "", "!", "abc", base64.b64encode(b"short").decode()]:
            with self.subTest(data=data):
                self.assertFalse(model.build_fence_map_data({"data": data})["geometry_available"])

    def test_out_of_range_points_are_excluded(self):
        result = model.build_fence_map_data({"data": encoded([(91, 181)])})
        self.assertFalse(result["geometry_available"])


if __name__ == "__main__":
    unittest.main()

