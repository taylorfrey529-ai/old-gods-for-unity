using System;

namespace OldGods.Core
{
    public sealed class DeterministicScheduler : RuntimeService
    {
        private readonly float fixedStepSeconds;
        private readonly int maxStepsPerAdvance;
        private double accumulator;

        public override string Name => "Deterministic Scheduler";
        public long TickIndex { get; private set; }
        public float FixedStepSeconds => fixedStepSeconds;

        public event Action<long, float> Tick;

        public DeterministicScheduler(float fixedStepSeconds = 0.1f, int maxStepsPerAdvance = 64)
        {
            if (fixedStepSeconds <= 0f)
                throw new ArgumentOutOfRangeException(nameof(fixedStepSeconds));
            if (maxStepsPerAdvance < 1)
                throw new ArgumentOutOfRangeException(nameof(maxStepsPerAdvance));

            this.fixedStepSeconds = fixedStepSeconds;
            this.maxStepsPerAdvance = maxStepsPerAdvance;
        }

        public int Advance(double elapsedSeconds)
        {
            if (!Initialized || elapsedSeconds <= 0d)
                return 0;

            accumulator += elapsedSeconds;
            int steps = 0;
            while (accumulator + 1e-9 >= fixedStepSeconds && steps < maxStepsPerAdvance)
            {
                accumulator -= fixedStepSeconds;
                TickIndex++;
                steps++;
                Tick?.Invoke(TickIndex, fixedStepSeconds);
            }

            if (steps == maxStepsPerAdvance && accumulator > fixedStepSeconds * maxStepsPerAdvance)
                accumulator = fixedStepSeconds * maxStepsPerAdvance;

            return steps;
        }

        public void Reset(long tickIndex = 0)
        {
            TickIndex = Math.Max(0, tickIndex);
            accumulator = 0d;
        }

        protected override void OnInitialize() { }

        protected override void OnShutdown()
        {
            Tick = null;
            Reset();
        }
    }
}

