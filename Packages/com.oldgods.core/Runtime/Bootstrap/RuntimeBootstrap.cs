using UnityEngine;

namespace OldGods.Core
{
    public enum RuntimeState
    {
        Uninitialized,
        Initializing,
        Running,
        Paused,
        ShuttingDown,
        Stopped
    }

    [DefaultExecutionOrder(-10000)]
    public sealed class RuntimeBootstrap : MonoBehaviour
    {
        [SerializeField] private OldGodGraphAsset startingGraph;
        [SerializeField] private int simulationSeed = 1;
        [SerializeField] [Min(0.01f)] private float fixedStepSeconds = 0.1f;
        [SerializeField] private bool persistAcrossScenes = true;

        public static RuntimeBootstrap Instance { get; private set; }

        public RuntimeState State { get; private set; } = RuntimeState.Uninitialized;
        public ServiceRegistry Services { get; private set; }
        public SimulationWorld World { get; private set; }

        private DeterministicScheduler scheduler;

        private void Awake()
        {
            if (Instance != null && Instance != this)
            {
                Destroy(gameObject);
                return;
            }

            Instance = this;
            if (persistAcrossScenes)
                DontDestroyOnLoad(gameObject);

            BuildRuntime();
        }

        private void Update()
        {
            if (State == RuntimeState.Running)
                scheduler.Advance(Time.unscaledDeltaTime);
        }

        private void OnDestroy()
        {
            if (Instance != this)
                return;

            ShutdownRuntime();
            Instance = null;
        }

        public void Pause()
        {
            if (State == RuntimeState.Running)
                State = RuntimeState.Paused;
        }

        public void Resume()
        {
            if (State == RuntimeState.Paused)
                State = RuntimeState.Running;
        }

        public void BuildRuntime()
        {
            if (State == RuntimeState.Running || State == RuntimeState.Initializing)
                return;

            State = RuntimeState.Initializing;
            Services = new ServiceRegistry();
            World = new SimulationWorld { Seed = simulationSeed };

            var diagnostics = new DiagnosticsService();
            var eventBus = new EventBus();
            scheduler = new DeterministicScheduler(fixedStepSeconds);
            RuntimeGraph graph = null;
            if (startingGraph != null && !GraphValidator.HasErrors(GraphValidator.Validate(startingGraph)))
                graph = new RuntimeGraph(startingGraph);

            var simulation = new SimulationService(World, scheduler, eventBus, diagnostics, graph);
            var rituals = new RitualService(World, eventBus, diagnostics);
            var persistence = new PersistenceService();
            var packs = new PackRegistry();

            Services.Register(diagnostics);
            Services.Register(eventBus);
            Services.Register(scheduler);
            Services.Register(packs);
            Services.Register(persistence);
            Services.Register(rituals);
            Services.Register(simulation);
            Services.InitializeAll();

            State = RuntimeState.Running;
            diagnostics.Record(DiagnosticLevel.Info, "Runtime", "Old Gods runtime is running.");
        }

        public void ShutdownRuntime()
        {
            if (Services == null || State == RuntimeState.Stopped || State == RuntimeState.Uninitialized)
                return;

            State = RuntimeState.ShuttingDown;
            Services.ShutdownAll();
            State = RuntimeState.Stopped;
        }
    }
}

