using System;
using System.Collections.Generic;
using System.IO;
using UnityEngine;

namespace OldGods.Core
{
    [Serializable]
    public sealed class JournalEntry
    {
        public long Tick;
        public string EventType;
        public string Payload;
    }

    [Serializable]
    public sealed class SimulationSnapshot
    {
        public string FormatVersion = "1";
        public string SaveId;
        public string CreatedUtc;
        public SimulationWorld World;
        public List<JournalEntry> Journal = new List<JournalEntry>();
    }

    public sealed class PersistenceService : RuntimeService
    {
        private readonly List<JournalEntry> journal = new List<JournalEntry>();

        public override string Name => "Persistence";
        public IReadOnlyList<JournalEntry> Journal => journal;

        public void Append(long tick, string eventType, string payload)
        {
            journal.Add(new JournalEntry
            {
                Tick = tick,
                EventType = eventType ?? string.Empty,
                Payload = payload ?? string.Empty
            });
        }

        public SimulationSnapshot Capture(SimulationWorld world)
        {
            if (world == null)
                throw new ArgumentNullException(nameof(world));

            return new SimulationSnapshot
            {
                SaveId = StableId.New("save").Value,
                CreatedUtc = DateTime.UtcNow.ToString("O"),
                World = world,
                Journal = new List<JournalEntry>(journal)
            };
        }

        public string ToJson(SimulationSnapshot snapshot, bool prettyPrint = true)
        {
            if (snapshot == null)
                throw new ArgumentNullException(nameof(snapshot));
            return JsonUtility.ToJson(snapshot, prettyPrint);
        }

        public SimulationSnapshot FromJson(string json)
        {
            if (string.IsNullOrWhiteSpace(json))
                throw new ArgumentException("Snapshot JSON is empty.", nameof(json));

            SimulationSnapshot snapshot = JsonUtility.FromJson<SimulationSnapshot>(json);
            if (snapshot == null || snapshot.World == null)
                throw new InvalidDataException("Snapshot JSON does not contain a world state.");

            snapshot.World.EnsureCollections();
            if (snapshot.Journal == null)
                snapshot.Journal = new List<JournalEntry>();
            return snapshot;
        }

        public void SaveToFile(SimulationSnapshot snapshot, string path)
        {
            if (string.IsNullOrWhiteSpace(path))
                throw new ArgumentException("Save path is empty.", nameof(path));

            string directory = Path.GetDirectoryName(path);
            if (!string.IsNullOrEmpty(directory))
                Directory.CreateDirectory(directory);

            string temporaryPath = path + ".tmp";
            File.WriteAllText(temporaryPath, ToJson(snapshot));
            if (File.Exists(path))
                File.Delete(path);
            File.Move(temporaryPath, path);
        }

        public SimulationSnapshot LoadFromFile(string path)
        {
            if (!File.Exists(path))
                throw new FileNotFoundException("Snapshot file does not exist.", path);
            return FromJson(File.ReadAllText(path));
        }

        public static string DefaultSavePath(string fileName = "old-gods-save.json")
        {
            return Path.Combine(Application.persistentDataPath, fileName);
        }

        protected override void OnInitialize() { }
        protected override void OnShutdown() => journal.Clear();
    }
}

